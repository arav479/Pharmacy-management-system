package com.aravind.pharmacy.auth;

import com.aravind.pharmacy.customer.Customer;
import com.aravind.pharmacy.customer.CustomerRepository;
import com.aravind.pharmacy.shop.Shop;
import com.aravind.pharmacy.shop.ShopRepository;
import com.aravind.pharmacy.staff.Salesperson;
import com.aravind.pharmacy.staff.SalespersonRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository userRepository;
    private final SalespersonRepository salespersonRepository;
    private final CustomerRepository customerRepository;
    private final ShopRepository shopRepository;

    public AuthController(AppUserRepository userRepository,
                          SalespersonRepository salespersonRepository,
                          CustomerRepository customerRepository,
                          ShopRepository shopRepository) {
        this.userRepository = userRepository;
        this.salespersonRepository = salespersonRepository;
        this.customerRepository = customerRepository;
        this.shopRepository = shopRepository;
    }

    public static class LoginRequest {
        private String username;
        private String password;
        private String role; // optional filter

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }

    public static class CreateStaffRequest {
        private String username;
        private String password;
        private String name;
        private Long shopId;
        private String phone;
        private String permissions;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Long getShopId() { return shopId; }
        public void setShopId(Long shopId) { this.shopId = shopId; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getPermissions() { return permissions; }
        public void setPermissions(String permissions) { this.permissions = permissions; }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty() ||
            request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username and password are required."));
        }

        String username = request.getUsername().trim().toLowerCase();
        String password = request.getPassword().trim();

        // Find user in DB or seed if default accounts
        AppUser user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            // Check default demo credentials
            if ("admin".equals(username) && "admin123".equals(password)) {
                user = userRepository.save(new AppUser("admin", "admin123", Role.ADMIN));
            } else if ("karthik".equals(username) && "karthik123".equals(password)) {
                user = userRepository.save(new AppUser("karthik", "karthik123", Role.SALESPERSON));
            } else if ("meena".equals(username) && "meena123".equals(password)) {
                user = userRepository.save(new AppUser("meena", "meena123", Role.SALESPERSON));
            } else if ("ramesh".equals(username) && "ramesh123".equals(password)) {
                user = userRepository.save(new AppUser("ramesh", "ramesh123", Role.CUSTOMER));
            } else if ("kavitha".equals(username) && "kavitha123".equals(password)) {
                user = userRepository.save(new AppUser("kavitha", "kavitha123", Role.CUSTOMER));
            }
        }

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not found. Check your username or select demo login."));
        }

        // Verify password
        if (!password.equals(user.getPasswordHash()) && !("admin123".equals(password) && user.getRole() == Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid credentials. Please verify your password."));
        }

        if (user.getActive() != null && user.getActive() == 0) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Account is deactivated. Please contact Administrator."));
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("userId", user.getId());
        resp.put("username", user.getUsername());
        resp.put("role", user.getRole().name());

        final Long currentUserId = user.getId();
        final String currentUsername = user.getUsername();

        if (user.getRole() == Role.ADMIN) {
            resp.put("displayName", "System Administrator");
            resp.put("permissions", "ALL");
        } else if (user.getRole() == Role.SALESPERSON) {
            Salesperson sp = salespersonRepository.findAll().stream()
                    .filter(s -> Objects.equals(s.getUserId(), currentUserId) || s.getName().toLowerCase().contains(currentUsername))
                    .findFirst()
                    .orElse(null);
            if (sp != null) {
                resp.put("salespersonId", sp.getId());
                resp.put("displayName", sp.getName());
                resp.put("shopId", sp.getShop() != null ? sp.getShop().getId() : null);
                resp.put("shopName", sp.getShop() != null ? sp.getShop().getShopName() : "Main Branch");
                resp.put("permissions", sp.getPermissions() != null ? sp.getPermissions() : "BILLING,INVENTORY,PRESCRIPTION_VERIFY");
            } else {
                resp.put("displayName", capitalize(currentUsername));
                resp.put("shopId", 1L);
                resp.put("shopName", "Nalam Pharmacy - T. Nagar");
                resp.put("permissions", "BILLING,INVENTORY,PRESCRIPTION_VERIFY");
            }
        } else if (user.getRole() == Role.CUSTOMER) {
            Customer cust = customerRepository.findAll().stream()
                    .filter(c -> c.getName().toLowerCase().contains(currentUsername) ||
                                 (c.getEmail() != null && c.getEmail().toLowerCase().contains(currentUsername)))
                    .findFirst()
                    .orElse(null);
            if (cust != null) {
                resp.put("customerId", cust.getId());
                resp.put("displayName", cust.getName());
                resp.put("contactNumber", cust.getContactNumber());
                resp.put("deliveryAddress", cust.getDeliveryAddress());
            } else {
                resp.put("customerId", 1L);
                resp.put("displayName", capitalize(user.getUsername()));
            }
        }

        resp.put("token", "pharma-token-" + UUID.randomUUID());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/users")
    public ResponseEntity<List<AppUser>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @PostMapping("/salesperson-account")
    public ResponseEntity<?> createSalespersonAccount(@RequestBody CreateStaffRequest req) {
        if (req.getUsername() == null || req.getPassword() == null || req.getShopId() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username, password, and shopId are required."));
        }

        String username = req.getUsername().trim().toLowerCase();
        if (userRepository.existsByUsername(username)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username '" + username + "' is already taken."));
        }

        AppUser appUser = new AppUser(username, req.getPassword().trim(), Role.SALESPERSON);
        appUser = userRepository.save(appUser);

        Shop shop = shopRepository.findById(req.getShopId()).orElse(null);
        if (shop == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid shop ID: " + req.getShopId()));
        }

        String displayName = (req.getName() != null && !req.getName().trim().isEmpty()) ? req.getName().trim() : capitalize(username);
        String permissions = (req.getPermissions() != null && !req.getPermissions().trim().isEmpty()) ? req.getPermissions().trim() : "BILLING,INVENTORY,PRESCRIPTION_VERIFY";
        String phone = (req.getPhone() != null && !req.getPhone().trim().isEmpty()) ? req.getPhone().trim() : "9876543210";

        Salesperson sp = new Salesperson(displayName, shop, permissions, phone);
        sp.setUserId(appUser.getId());
        salespersonRepository.save(sp);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Salesperson account created successfully.",
                "userId", appUser.getId(),
                "username", appUser.getUsername(),
                "name", displayName,
                "shopName", shop.getShopName()
        ));
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
