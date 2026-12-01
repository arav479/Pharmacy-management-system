package com.aravind.pharmacy.billing;

import com.aravind.pharmacy.billing.dto.SaleRequest;
import com.aravind.pharmacy.common.exception.BusinessRuleException;
import com.aravind.pharmacy.common.exception.ResourceNotFoundException;
import com.aravind.pharmacy.customer.Customer;
import com.aravind.pharmacy.customer.CustomerRepository;
import com.aravind.pharmacy.inventory.Stock;
import com.aravind.pharmacy.inventory.StockRepository;
import com.aravind.pharmacy.medicine.Medicine;
import com.aravind.pharmacy.prescription.Prescription;
import com.aravind.pharmacy.prescription.PrescriptionRepository;
import com.aravind.pharmacy.prescription.RxStatus;
import com.aravind.pharmacy.shop.Shop;
import com.aravind.pharmacy.shop.ShopRepository;
import com.aravind.pharmacy.staff.Salesperson;
import com.aravind.pharmacy.staff.SalespersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class BillingService {

    private final SaleRepository saleRepository;
    private final StockRepository stockRepository;
    private final ShopRepository shopRepository;
    private final CustomerRepository customerRepository;
    private final SalespersonRepository salespersonRepository;
    private final PrescriptionRepository prescriptionRepository;

    public BillingService(SaleRepository saleRepository,
                          StockRepository stockRepository,
                          ShopRepository shopRepository,
                          CustomerRepository customerRepository,
                          SalespersonRepository salespersonRepository,
                          PrescriptionRepository prescriptionRepository) {
        this.saleRepository = saleRepository;
        this.stockRepository = stockRepository;
        this.shopRepository = shopRepository;
        this.customerRepository = customerRepository;
        this.salespersonRepository = salespersonRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    @Transactional
    public Sale recordSale(SaleRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessRuleException("Cannot complete sale without any medicines in the bill");
        }

        Shop shop = shopRepository.findById(request.getShopId())
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found with id: " + request.getShopId()));

        Customer customer = null;
        if (request.getCustomerId() != null) {
            customer = customerRepository.findById(request.getCustomerId()).orElse(null);
        }

        Salesperson salesperson = null;
        if (request.getSalespersonId() != null) {
            salesperson = salespersonRepository.findById(request.getSalespersonId()).orElse(null);
        }

        Prescription prescription = null;
        if (request.getPrescriptionId() != null) {
            prescription = prescriptionRepository.findById(request.getPrescriptionId()).orElse(null);
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        List<SaleItem> saleItems = new ArrayList<>();

        for (SaleRequest.Item itemReq : request.getItems()) {
            Stock stock = stockRepository.findById(itemReq.getStockId())
                    .orElseThrow(() -> new ResourceNotFoundException("Stock batch not found with id: " + itemReq.getStockId()));

            Medicine medicine = stock.getMedicine();

            // -------------------------------------------------------------
            // SRS CONSTRAINT: Block prescription-only medicines without an
            // approved prescription!
            // -------------------------------------------------------------
            if (Boolean.TRUE.equals(medicine.getPrescriptionRequired())) {
                if (prescription == null) {
                    throw new BusinessRuleException("Sale blocked: prescription required");
                }
                if (prescription.getStatus() != RxStatus.APPROVED) {
                    throw new BusinessRuleException("Sale blocked: prescription required");
                }
            }

            // Check stock quantity
            if (stock.getQuantity() < itemReq.getQuantity()) {
                throw new BusinessRuleException("Insufficient stock for " + medicine.getName()
                        + " in batch " + stock.getBatchNumber() + ". Available: " + stock.getQuantity()
                        + ", requested: " + itemReq.getQuantity());
            }

            // Deduct stock quantity
            stock.setQuantity(stock.getQuantity() - itemReq.getQuantity());
            stockRepository.save(stock);

            // Compute line item total using medicine selling price
            BigDecimal lineTotal = medicine.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            subtotal = subtotal.add(lineTotal);

            SaleItem saleItem = new SaleItem(stock, itemReq.getQuantity(), medicine.getPrice());
            saleItems.add(saleItem);
        }

        BigDecimal discount = request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO;
        BigDecimal tax = request.getTax() != null ? request.getTax() : BigDecimal.ZERO;
        BigDecimal total = subtotal.subtract(discount).add(tax);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }

        Sale sale = new Sale(
                customer,
                shop,
                salesperson,
                prescription,
                LocalDateTime.now(),
                discount,
                tax,
                request.getPaymentMode() != null ? request.getPaymentMode() : "CASH",
                total
        );

        for (SaleItem si : saleItems) {
            sale.addItem(si);
        }

        return saleRepository.save(sale);
    }

    @Transactional(readOnly = true)
    public List<Sale> getAllSales() {
        return saleRepository.findAllByOrderBySaleDateDesc();
    }

    @Transactional(readOnly = true)
    public Sale getSaleById(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale transaction not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Sale> getSalesByShop(Long shopId) {
        return saleRepository.findByShopIdOrderBySaleDateDesc(shopId);
    }

    /**
     * Dashboard analytics calculating total sales, profit/loss,
     * and chart breakdowns (by date, by category, and by shop).
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getSalesDashboard() {
        List<Sale> allSales = saleRepository.findAllWithItemsAndMedicines();

        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;

        Map<LocalDate, BigDecimal> salesByDate = new TreeMap<>();
        Map<LocalDate, BigDecimal> profitByDate = new TreeMap<>();
        Map<String, BigDecimal> salesByCategory = new HashMap<>();
        Map<String, BigDecimal> salesByShop = new HashMap<>();

        for (Sale sale : allSales) {
            totalRevenue = totalRevenue.add(sale.getTotalAmount());
            LocalDate date = sale.getSaleDate().toLocalDate();

            salesByDate.put(date, salesByDate.getOrDefault(date, BigDecimal.ZERO).add(sale.getTotalAmount()));

            String shopName = sale.getShop() != null ? sale.getShop().getShopName() : "Unknown Branch";
            salesByShop.put(shopName, salesByShop.getOrDefault(shopName, BigDecimal.ZERO).add(sale.getTotalAmount()));

            BigDecimal saleCost = BigDecimal.ZERO;
            for (SaleItem item : sale.getItems()) {
                if (item.getStock() != null) {
                    BigDecimal unitCost = item.getStock().getPurchasePrice() != null ? item.getStock().getPurchasePrice() : BigDecimal.ZERO;
                    BigDecimal itemCost = unitCost.multiply(BigDecimal.valueOf(item.getQuantity()));
                    saleCost = saleCost.add(itemCost);

                    if (item.getStock().getMedicine() != null) {
                        String category = item.getStock().getMedicine().getCategory();
                        BigDecimal lineRevenue = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                        salesByCategory.put(category, salesByCategory.getOrDefault(category, BigDecimal.ZERO).add(lineRevenue));
                    }
                }
            }
            totalCost = totalCost.add(saleCost);

            BigDecimal saleProfit = sale.getTotalAmount().subtract(saleCost);
            profitByDate.put(date, profitByDate.getOrDefault(date, BigDecimal.ZERO).add(saleProfit));
        }

        BigDecimal netProfit = totalRevenue.subtract(totalCost);
        double marginPercent = totalRevenue.compareTo(BigDecimal.ZERO) > 0
                ? (netProfit.doubleValue() / totalRevenue.doubleValue()) * 100.0
                : 0.0;

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalSalesCount", allSales.size());
        dashboard.put("totalRevenue", totalRevenue);
        dashboard.put("totalCost", totalCost);
        dashboard.put("netProfit", netProfit);
        dashboard.put("profitMarginPercent", Math.round(marginPercent * 10.0) / 10.0);

        // Chart 1: Sales and profit by date
        List<Map<String, Object>> chartByDate = new ArrayList<>();
        for (LocalDate d : salesByDate.keySet()) {
            Map<String, Object> point = new HashMap<>();
            point.put("date", d.toString());
            point.put("revenue", salesByDate.get(d));
            point.put("profit", profitByDate.getOrDefault(d, BigDecimal.ZERO));
            chartByDate.add(point);
        }
        dashboard.put("salesByDate", chartByDate);

        // Chart 2: Sales by category
        List<Map<String, Object>> chartByCategory = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : salesByCategory.entrySet()) {
            Map<String, Object> point = new HashMap<>();
            point.put("category", entry.getKey());
            point.put("revenue", entry.getValue());
            chartByCategory.add(point);
        }
        dashboard.put("salesByCategory", chartByCategory);

        // Chart 3: Sales by shop
        List<Map<String, Object>> chartByShop = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : salesByShop.entrySet()) {
            Map<String, Object> point = new HashMap<>();
            point.put("shopName", entry.getKey());
            point.put("revenue", entry.getValue());
            chartByShop.add(point);
        }
        dashboard.put("salesByShop", chartByShop);

        return dashboard;
    }
}
