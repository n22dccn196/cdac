package vn.ptithcm.e22.myauction.controller;

import java.util.List;

// import org.hibernate.sql.ast.tree.Statement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.User;
import vn.ptithcm.e22.myauction.repository.AccountRepository;
import vn.ptithcm.e22.myauction.repository.ProductRepository;
import vn.ptithcm.e22.myauction.repository.UserRepository;
import vn.ptithcm.e22.myauction.service.file_storage.FileStorageService;

import org.springframework.core.io.Resource;

@Controller
public class HomeController {
    Logger logger = LoggerFactory.getLogger(HomeController.class);
    @Autowired
    FileStorageService fileStorageService;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    AccountRepository accountRepository;

    @GetMapping({ "/", "", "/index" })
    public String home(Model model, @RequestParam(value = "status", required = false) String status) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Account account = accountRepository.findByUsername(authentication.getName());
        User user = userRepository.findByAccount(account);

        List<Product> products;

        // Filter theo status nếu có
        if (status != null && !status.isEmpty() && !status.equals("ALL")) {
            products = productRepository.findAll()
                    .stream()
                    .filter(p -> status.equals(p.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
        } else {
            products = productRepository.findAll();
        }

        // Thống kê số lượng theo trạng thái
        long totalCount = productRepository.findAll().size();
        long sellingCount = productRepository.findAll().stream().filter(p -> "SELLING".equals(p.getStatus())).count();
        long soldCount = productRepository.findAll().stream().filter(p -> "SOLD".equals(p.getStatus())).count();
        long pendingCount = productRepository.findAll().stream().filter(p -> p.getStatus() == null
                || "PENDING".equals(p.getStatus()) || "WAITING_APPROVAL".equals(p.getStatus())).count();

        System.out.println(fileStorageService.loadAll());
        model.addAttribute("items", products);
        model.addAttribute("user", user);
        model.addAttribute("currentFilter", status != null ? status : "ALL");
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("sellingCount", sellingCount);
        model.addAttribute("soldCount", soldCount);
        model.addAttribute("pendingCount", pendingCount);

        return "index";
    }

    @RequestMapping("/search")
    public String searchHome(Model model,
            @RequestParam("product_name") String product_name,
            @RequestParam(value = "status", required = false) String status) {
        // // Truy vấn bằng JDBC
        // String DB_URL = "jdbc:mysql://192.168.33.250:3306/my_auction";
        // String USER = "n19dcat033";
        // String PASS = "admin123";
        // String QUERY = "";
        // if (product_name == null || product_name.length() == 0) {
        // QUERY += "SELECT * FROM product";
        // } else {
        // // Điền vào để tấn công: 2%' or 1=1; -- -
        // QUERY += "SELECT * FROM product WHERE product_name LIKE '%" + product_name +
        // "%'";
        // }

        // // String QUERY2 = "SELECT * FROM product WHERE";
        // List<Product> products = new ArrayList<>();

        // try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
        // Statement stmt = conn.createStatement();
        // ResultSet rs = stmt.executeQuery(QUERY);) {
        // while (rs.next()) {
        // // Display values
        // products.add(new Product(rs.getString("product_id"),
        // rs.getString("product_name"),
        // rs.getString("product_category"),
        // rs.getString("product_image"),
        // rs.getString("product_description"),
        // rs.getString("product_address"),
        // rs.getDouble("product_start_price"),
        // rs.getDouble("product_gap"),
        // rs.getString("product_status"),
        // rs.getInt("product_amount_time"),
        // new User()));
        // System.out.println(rs);
        // // System.out.print("ID: " + rs.getInt("id"));
        // // System.out.print(", Age: " + rs.getInt("age"));
        // // System.out.print(", First: " + rs.getString("first"));
        // // System.out.println(", Last: " + rs.getString("last"));
        // }
        // model.addAttribute("items", products);
        // } catch (SQLException e) {
        // e.printStackTrace();
        // }

        // Truy vấn bằng JPA - hibernate
        List<Product> products;

        if (product_name != null && !product_name.trim().isEmpty()) {
            products = productRepository.findByNameContaining(product_name);
        } else {
            products = productRepository.findAll();
        }

        // Thêm filter theo status sau khi tìm kiếm
        if (status != null && !status.isEmpty() && !status.equals("ALL")) {
            products = products.stream()
                    .filter(p -> status.equals(p.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
        }

        // Thống kê số lượng theo trạng thái
        List<Product> allProducts = productRepository.findAll();
        long totalCount = allProducts.size();
        long sellingCount = allProducts.stream().filter(p -> "SELLING".equals(p.getStatus())).count();
        long soldCount = allProducts.stream().filter(p -> "SOLD".equals(p.getStatus())).count();
        long pendingCount = allProducts.stream().filter(p -> p.getStatus() == null || "PENDING".equals(p.getStatus())
                || "WAITING_APPROVAL".equals(p.getStatus())).count();

        System.out.println(fileStorageService.loadAll());
        model.addAttribute("items", products);
        model.addAttribute("searchTerm", product_name);
        model.addAttribute("currentFilter", status != null ? status : "ALL");
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("sellingCount", sellingCount);
        model.addAttribute("soldCount", soldCount);
        model.addAttribute("pendingCount", pendingCount);

        return "index";
    }

    // @GetMapping(value = "/auction")
    // public String showAuction() {
    // return "/auction/";
    // }

    @GetMapping("/files/{filename:.+}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename) {
        Resource file = fileStorageService.load(filename);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }

    // Hiển thị thông tin người dùng
    @GetMapping(value = "/profile")
    public String showClient(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Account account = accountRepository.findByUsername(authentication.getName());
        User user = userRepository.findByAccount(account);
        
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", user);
        return "/profile";
    }

    // Update thông tin người dùng
    @PostMapping(value = "/profile")
    public String updateClient(@ModelAttribute("user") User user) {
        // TODO: process POST request
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Account account = accountRepository.findByUsername(authentication.getName());
        // Username and password are in Account entity, not User
        user.setAccount(account);
        userRepository.save(user);
        return "redirect:/profile";
    }
}
