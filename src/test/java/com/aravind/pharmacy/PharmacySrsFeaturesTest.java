package com.aravind.pharmacy;

import com.aravind.pharmacy.billing.BillingService;
import com.aravind.pharmacy.billing.Sale;
import com.aravind.pharmacy.billing.dto.SaleRequest;
import com.aravind.pharmacy.common.exception.BusinessRuleException;
import com.aravind.pharmacy.customer.Customer;
import com.aravind.pharmacy.customer.CustomerRepository;
import com.aravind.pharmacy.inventory.*;
import com.aravind.pharmacy.inventory.dto.StockAvailabilityResponse;
import com.aravind.pharmacy.inventory.dto.StockResponse;
import com.aravind.pharmacy.medicine.Medicine;
import com.aravind.pharmacy.medicine.MedicineRepository;
import com.aravind.pharmacy.prescription.Prescription;
import com.aravind.pharmacy.prescription.PrescriptionService;
import com.aravind.pharmacy.prescription.RxStatus;
import com.aravind.pharmacy.shop.Shop;
import com.aravind.pharmacy.shop.ShopRepository;
import com.aravind.pharmacy.staff.Salesperson;
import com.aravind.pharmacy.staff.SalespersonService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PharmacySrsFeaturesTest {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private SalespersonService salespersonService;

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private StockTransferService stockTransferService;

    @Autowired
    private StockService stockService;

    @Autowired
    private BillingService billingService;

    @Test
    @DisplayName("Item #6: Block prescription-only medicines without an approved prescription")
    void testBlockPrescriptionMedicineWithoutApprovedRx() {
        // Find or create prescription-required medicine
        Medicine rxMed = medicineRepository.findAll().stream()
                .filter(m -> Boolean.TRUE.equals(m.getPrescriptionRequired()))
                .findFirst()
                .orElseGet(() -> medicineRepository.save(new Medicine("Amox Test 500", "Antibiotic", "Cipla", BigDecimal.valueOf(100.00), true)));

        Shop shop = shopRepository.findAll().get(0);
        Stock stock = stockRepository.findByShopIdAndMedicineId(shop.getId(), rxMed.getId()).stream()
                .filter(s -> s.getQuantity() > 5)
                .findFirst()
                .orElseGet(() -> stockRepository.save(new Stock(rxMed, shop, "TEST-RX-01", 50, LocalDate.now().plusMonths(6), 10, "R1", BigDecimal.valueOf(60.00))));

        // Create SaleRequest WITHOUT prescription
        SaleRequest req = new SaleRequest();
        req.setShopId(shop.getId());
        req.setPaymentMode("CASH");
        req.setItems(List.of(new SaleRequest.Item(stock.getId(), 2)));

        // Expect BusinessRuleException: "Sale blocked: prescription required"
        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> billingService.recordSale(req));
        assertEquals("Sale blocked: prescription required", ex.getMessage());
    }

    @Test
    @DisplayName("Item #6 (Success): Sale succeeds when an APPROVED prescription is attached")
    void testAllowSaleWithApprovedPrescription() {
        Medicine rxMed = medicineRepository.findAll().stream()
                .filter(m -> Boolean.TRUE.equals(m.getPrescriptionRequired()))
                .findFirst()
                .orElseGet(() -> medicineRepository.save(new Medicine("Cipro Test 500", "Antibiotic", "Cipla", BigDecimal.valueOf(100.00), true)));

        Shop shop = shopRepository.findAll().get(0);
        Stock stock = stockRepository.findByShopIdAndMedicineId(shop.getId(), rxMed.getId()).stream()
                .filter(s -> s.getQuantity() > 5)
                .findFirst()
                .orElseGet(() -> stockRepository.save(new Stock(rxMed, shop, "TEST-RX-02", 50, LocalDate.now().plusMonths(6), 10, "R1", BigDecimal.valueOf(60.00))));

        Customer customer = customerRepository.findAll().get(0);

        // Upload and approve a prescription for this customer
        Prescription rx = prescriptionService.uploadPrescription(customer.getId(), "doc_test.pdf", "Prescribed antibiotic");
        Prescription approvedRx = prescriptionService.approvePrescription(rx.getId(), null);
        assertEquals(RxStatus.APPROVED, approvedRx.getStatus());

        // Sale with approved prescription
        SaleRequest req = new SaleRequest();
        req.setShopId(shop.getId());
        req.setCustomerId(customer.getId());
        req.setPrescriptionId(approvedRx.getId());
        req.setPaymentMode("UPI");
        req.setItems(List.of(new SaleRequest.Item(stock.getId(), 1)));

        Sale sale = billingService.recordSale(req);
        assertNotNull(sale.getId());
        assertEquals(customer.getId(), sale.getCustomer().getId());
        assertEquals(approvedRx.getId(), sale.getPrescription().getId());
    }

    @Test
    @DisplayName("Item #7: Low-stock and near-expiry alerts query")
    void testAlertsQuery() {
        List<StockResponse> lowStock = stockService.getLowStockAlerts(null);
        List<StockResponse> expiring = stockService.getExpiringAlerts(null, 60);

        assertNotNull(lowStock);
        assertNotNull(expiring);
        // Low stock items must have quantity <= reorderLevel
        for (StockResponse s : lowStock) {
            assertTrue(s.quantity() <= s.reorderLevel());
        }
    }

    @Test
    @DisplayName("Item #8: Prescription upload by customer, approval / rejection by salesperson")
    void testPrescriptionWorkflow() {
        Customer customer = customerRepository.findAll().get(0);

        // 1. Upload creates PENDING
        Prescription rx = prescriptionService.uploadPrescription(customer.getId(), "my_rx_scan.jpg", "Take twice daily");
        assertEquals(RxStatus.PENDING, rx.getStatus());
        assertEquals(customer.getId(), rx.getCustomer().getId());

        // 2. Salesperson approves
        Prescription approved = prescriptionService.approvePrescription(rx.getId(), null);
        assertEquals(RxStatus.APPROVED, approved.getStatus());
        assertNotNull(approved.getVerifiedAt());

        // 3. Test rejection workflow
        Prescription rx2 = prescriptionService.uploadPrescription(customer.getId(), "bad_rx.jpg", "Blurry image");
        Prescription rejected = prescriptionService.rejectPrescription(rx2.getId(), null, "Image illegible");
        assertEquals(RxStatus.REJECTED, rejected.getStatus());
        assertTrue(rejected.getNotes().contains("Reason: Image illegible"));
    }

    @Test
    @DisplayName("Item #9: Multiple shops with salesperson accounts assigned to a shop")
    void testMultipleShopsWithSalespersonAssigned() {
        List<Shop> shops = shopRepository.findAll();
        assertTrue(shops.size() >= 2, "Should have multiple shops");

        Shop shop = shops.get(0);
        Salesperson sp = salespersonService.createSalesperson("Arun Kumar", shop.getId(), "BILLING", "9840112233");
        assertNotNull(sp.getId());
        assertEquals(shop.getId(), sp.getShop().getId());

        List<Salesperson> shopStaff = salespersonService.getByShopId(shop.getId());
        assertTrue(shopStaff.stream().anyMatch(s -> s.getName().equals("Arun Kumar")));
    }

    @Test
    @DisplayName("Item #10: Stock transfer between shops, blocked if source shop doesn't have enough (@Transactional)")
    void testStockTransferAndBlock() {
        List<Shop> shops = shopRepository.findAll();
        Shop sourceShop = shops.get(0);
        Shop destShop = shops.get(1);

        Medicine med = medicineRepository.findAll().get(0);
        String batchNumber = "TRF-BATCH-" + System.currentTimeMillis();

        // Create initial stock of 10 units at source shop
        Stock srcStock = stockRepository.save(new Stock(med, sourceShop, batchNumber, 10,
                LocalDate.now().plusMonths(12), 5, "R1", BigDecimal.valueOf(15.00)));

        // Attempt 1: Try transferring 20 units (greater than available 10) -> Must be blocked!
        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () ->
                stockTransferService.transferStock(med.getId(), sourceShop.getId(), destShop.getId(), batchNumber, 20, "Over limit transfer"));

        assertTrue(ex.getMessage().contains("Stock transfer blocked: source shop only has 10 units available"));

        // Attempt 2: Transfer valid 4 units -> Must succeed
        StockTransfer transfer = stockTransferService.transferStock(med.getId(), sourceShop.getId(), destShop.getId(), batchNumber, 4, "Balancing stock");
        assertNotNull(transfer.getId());
        assertEquals(4, transfer.getQuantity());

        // Check source stock decreased to 6
        Stock updatedSrc = stockRepository.findByShopIdAndMedicineIdAndBatchNumber(sourceShop.getId(), med.getId(), batchNumber).get();
        assertEquals(6, updatedSrc.getQuantity());

        // Check destination stock increased by 4
        Stock updatedDst = stockRepository.findByShopIdAndMedicineIdAndBatchNumber(destShop.getId(), med.getId(), batchNumber).get();
        assertEquals(4, updatedDst.getQuantity());
    }

    @Test
    @DisplayName("Item #11: Sales and profit/loss dashboard with 2-3 charts data")
    void testSalesAndProfitLossDashboard() {
        Map<String, Object> dashboard = billingService.getSalesDashboard();

        assertNotNull(dashboard);
        assertTrue(dashboard.containsKey("totalRevenue"));
        assertTrue(dashboard.containsKey("totalCost"));
        assertTrue(dashboard.containsKey("netProfit"));
        assertTrue(dashboard.containsKey("profitMarginPercent"));

        // 3 charts data
        assertTrue(dashboard.containsKey("salesByDate"));
        assertTrue(dashboard.containsKey("salesByCategory"));
        assertTrue(dashboard.containsKey("salesByShop"));
    }

    @Test
    @DisplayName("Item #12: Customer checks whether a medicine is in stock across branches")
    void testCustomerMedicineAvailabilityCheck() {
        Medicine med = medicineRepository.findAll().get(0);
        StockAvailabilityResponse response = stockService.checkAvailability(med.getId());

        assertNotNull(response);
        assertEquals(med.getId(), response.medicineId());
        assertEquals(med.getName(), response.medicineName());
        assertNotNull(response.shopStocks());
    }
}
