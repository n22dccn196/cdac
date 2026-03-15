package vn.ptithcm.e22.myauction.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.entity.CommissionHistory;
import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.User;
import vn.ptithcm.e22.myauction.entity.Auction_Detail;
import vn.ptithcm.e22.myauction.repository.AccountRepository;
import vn.ptithcm.e22.myauction.repository.CommissionHistoryRepository;
import vn.ptithcm.e22.myauction.repository.ProductRepository;
import vn.ptithcm.e22.myauction.repository.UserRepository;
import vn.ptithcm.e22.myauction.entity.PaymentRequest;
import vn.ptithcm.e22.myauction.repository.PaymentRequestRepository;
import vn.ptithcm.e22.myauction.entity.WinnerTransfer;
import vn.ptithcm.e22.myauction.repository.WinnerTransferRepository;
import vn.ptithcm.e22.myauction.dto.UnpaidAssetDTO;
import vn.ptithcm.e22.myauction.repository.AuctionRepository;
import vn.ptithcm.e22.myauction.service.AccountService;
import vn.ptithcm.e22.myauction.service.UserService;

import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Collections;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;

@Controller
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private AccountService accountService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private CommissionHistoryRepository commissionHistoryRepository;
    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private PaymentRequestRepository paymentRequestRepository;

    @Autowired
    private WinnerTransferRepository winnerTransferRepository;

    public AdminController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        // Get some basic statistics for the dashboard
        List<User> users = userRepository.findAll();
        List<Product> products = productRepository.findAll();

        model.addAttribute("totalUsers", users.size());
        model.addAttribute("totalProducts", products.size());

        // Count products by status
        long pendingProducts = products.stream().filter(p -> "PENDING".equals(p.getStatus())).count();
        long approvedProducts = products.stream().filter(p -> "APPROVED".equals(p.getStatus())).count();
        long sellingProducts = products.stream().filter(p -> "SELLING".equals(p.getStatus())).count();
        long soldProducts = products.stream().filter(p -> "SOLD".equals(p.getStatus())).count();

        model.addAttribute("pendingProducts", pendingProducts);
        model.addAttribute("approvedProducts", approvedProducts);
        model.addAttribute("sellingProducts", sellingProducts);
        model.addAttribute("soldProducts", soldProducts);

        // Count products by category
        long transportProducts = products.stream().filter(p -> "Transport".equals(p.getCategory())).count();
        long electronicProducts = products.stream().filter(p -> "Electronic".equals(p.getCategory())).count();
        long clothProducts = products.stream().filter(p -> "Cloth".equals(p.getCategory())).count();

        model.addAttribute("transportProducts", transportProducts);
        model.addAttribute("electronicProducts", electronicProducts);
        model.addAttribute("clothProducts", clothProducts);

        return "/admin/dashboard";
    }

    @GetMapping("/admin/accounts")
    @Transactional
    public String listRegisteredUsers(Model model) {
        List<User> users = userRepository.findAll();
        
        // Debug: Kiểm tra role của từng user
        System.out.println("=== ADMIN ACCOUNTS DEBUG ===");
        for (User user : users) {
            System.out.println("User: " + user.getName());
            if (user.getAccount() != null) {
                System.out.println("  Account: " + user.getAccount().getUsername());
                System.out.println("  Role ID: " + (user.getAccount().getRole() != null ? user.getAccount().getRole().getId() : "NULL"));
                System.out.println("  Role Name: " + (user.getAccount().getRole() != null ? user.getAccount().getRole().getName() : "NULL"));
            } else {
                System.out.println("  Account: NULL");
            }
        }
        System.out.println("============================");
        
        model.addAttribute("users", users);
        return "/admin/accounts";
    }


    @GetMapping("/admin/clients")
    public String listClient(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "/admin/clients";
    }

    // Hiển thị thông tin người dùng
    @GetMapping(value = "/admin/update_client/{id}")
    public String showClient(@PathVariable("id") String id, Model model) {
        // TODO: process GET request
        model.addAttribute("user", userRepository.findById(id));
        return "/admin/update_client";
    }

    // Update thông tin người dùng
    @PostMapping(value = "/admin/update_client/{id}")
    public String updateClient(@PathVariable("id") String id, @ModelAttribute("user") User user) {
        // TODO: process POST request
        user.setAccount(user.getAccount());
        System.out.println(user.getStatus());
        userRepository.save(user);
        return "redirect:/admin/clients";
    }

    // Hiển thị trang hỏi xóa người dùng
    @GetMapping(value = "/admin/delete_client/{id}")
    public String showDelete(@PathVariable("id") String id, Model model) {
        // TODO: process GET request
        model.addAttribute("user", userRepository.findById(id));
        return "/admin/delete_client";
    }

    // Xóa người dùng
    @PostMapping(value = "/admin/delete_client/{id}")
    public String afterDeleteClient(@PathVariable("id") String id, @ModelAttribute("user") User user) {
        // TODO: process POST request
        System.out.println("Chưa làm xóa client");
        return "redirect:/admin/clients";
    }

    // Danh sách sản phẩm
    @GetMapping("/admin/products")
    public String getProducts(Model model) {

        List<Product> products = productRepository.findAll();

        model.addAttribute("products", products);
        return "/admin/products";
    }

    // Hiển thị thông tin chi tiết sản phẩm
    @GetMapping(value = "/admin/product_detail/{id}")
    public String showProductDetail(@PathVariable("id") String id, Model model) {
        try {
            Product product = productRepository.findById(id);
            if (product == null) {
                model.addAttribute("error", "Không tìm thấy sản phẩm");
                model.addAttribute("product", null);
                model.addAttribute("commissionHistory", Collections.emptyList());
                model.addAttribute("auctionDetails", Collections.emptyList());
                model.addAttribute("latestCounterOffer", null);
                return "/admin/product_detail";
            }

            model.addAttribute("product", product);

            // Lấy lịch sử thương lượng hoa hồng
            List<CommissionHistory> commissionHistory = commissionHistoryRepository
                    .findByProductOrderByRequestTimeDesc(product);
            model.addAttribute("commissionHistory",
                    commissionHistory != null ? commissionHistory : Collections.emptyList());

            // Tìm counter offer mới nhất (nếu có)
            CommissionHistory latestCounterOffer = null;
            if (commissionHistory != null && !commissionHistory.isEmpty()) {
                latestCounterOffer = commissionHistory.stream()
                        .filter(h -> "COUNTER_OFFER".equals(h.getResponseStatus()))
                        .findFirst()
                        .orElse(null);
            }
            model.addAttribute("latestCounterOffer", latestCounterOffer);

            // Lấy lịch sử đấu giá
            List<Auction_Detail> auctionDetails = auctionRepository.findAllByProduct(id);
            model.addAttribute("auctionDetails", auctionDetails != null ? auctionDetails : Collections.emptyList());

        } catch (Exception e) {
            e.printStackTrace(); // Debug
            model.addAttribute("error", "Có lỗi xảy ra khi tải thông tin sản phẩm: " + e.getMessage());
            model.addAttribute("product", null);
            model.addAttribute("commissionHistory", Collections.emptyList());
            model.addAttribute("auctionDetails", Collections.emptyList());
            model.addAttribute("latestCounterOffer", null);
        }

        return "/admin/product_detail";
    }

    @PostMapping("/admin/create_commission/{id}")
    public String createCommission(@PathVariable("id") String id,
            @RequestParam("commissionPercentage") Double commissionPercentage,
            @RequestParam("adminNote") String adminNote,
            RedirectAttributes redirectAttributes) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Account account = accountRepository.findByUsername(authentication.getName());
            User admin = userRepository.findByAccount(account);

            Product product = productRepository.findById(id);
            if (product != null) {
                // Deactivate previous commission requests
                List<CommissionHistory> activeRequests = commissionHistoryRepository
                        .findByProductAndIsActiveTrue(product);
                for (CommissionHistory request : activeRequests) {
                    request.setIsActive(false);
                    commissionHistoryRepository.save(request);
                }

                // Create new commission history
                CommissionHistory history = new CommissionHistory();
                history.setProduct(product);
                history.setRequestedBy(admin);
                history.setCommissionPercentage(commissionPercentage);
                history.setRequestTime(LocalDateTime.now());
                history.setResponseStatus("PENDING");
                history.setAdminNote(adminNote);
                history.setIsActive(true);
                commissionHistoryRepository.save(history);

                // Update product
                product.setCommissionPercentage(commissionPercentage);
                product.setStatus("COMMISSION_PENDING");
                productRepository.save(product);

                redirectAttributes.addFlashAttribute("success", "Đã gửi yêu cầu hoa hồng thành công");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/admin/product_detail/" + id;
    }

    // Set commission percentage for product with history
    @PostMapping("/admin/set_commission/{id}")
    public String setCommission(@PathVariable("id") String id,
            @RequestParam("commissionPercentage") Double commissionPercentage,
            @RequestParam("adminNote") String adminNote,
            RedirectAttributes redirectAttributes) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Account account = accountRepository.findByUsername(authentication.getName());
            User admin = userRepository.findByAccount(account);

            Product product = productRepository.findById(id);
            if (product != null) {
                // Deactivate previous commission requests
                List<CommissionHistory> activeRequests = commissionHistoryRepository
                        .findByProductAndIsActiveTrue(product);
                for (CommissionHistory request : activeRequests) {
                    request.setIsActive(false);
                    commissionHistoryRepository.save(request);
                }

                // Create new commission history
                CommissionHistory history = new CommissionHistory();
                history.setProduct(product);
                history.setRequestedBy(admin);
                history.setCommissionPercentage(commissionPercentage);
                history.setRequestTime(LocalDateTime.now());
                history.setResponseStatus("PENDING");
                history.setAdminNote(adminNote);
                history.setIsActive(true);
                commissionHistoryRepository.save(history);

                // Update product
                product.setCommissionPercentage(commissionPercentage);
                product.setStatus("COMMISSION_PENDING");
                productRepository.save(product);

                redirectAttributes.addFlashAttribute("success", "Đã gửi yêu cầu hoa hồng thành công");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/admin/product_detail/" + id;
    }

    // View commission history
    @GetMapping("/admin/commission_history/{id}")
    public String viewCommissionHistory(@PathVariable("id") String id, Model model) {
        Product product = productRepository.findById(id);
        List<CommissionHistory> history = commissionHistoryRepository
                .findByProductOrderByRequestTimeDesc(product);

        model.addAttribute("product", product);
        model.addAttribute("commissionHistory", history);
        return "admin/commission_history";
    }

    /**
     * Accept counter offer from seller by historyId (OLD METHOD - RENAMED)
     * Đổi mapping để tránh conflict
     */
    @PostMapping("/admin/accept_counter_offer_by_history/{historyId}")
    public String acceptCounterOfferByHistoryId(@PathVariable("historyId") Long historyId) {
        CommissionHistory history = commissionHistoryRepository.findById(historyId).orElse(null);
        if (history != null && "COUNTER_OFFER".equals(history.getResponseStatus())) {
            // Update product with counter offer percentage
            Product product = history.getProduct();
            product.setCommissionPercentage(history.getCounterOfferPercentage());
            product.setCommissionApproved(true);
            product.setStatus("COMMISSION_ACCEPTED");
            productRepository.save(product);

            // Update history
            history.setResponseStatus("COUNTER_ACCEPTED");
            commissionHistoryRepository.save(history);
        }
        return "redirect:/admin/commission_history/" + (history != null ? history.getProduct().getId() : "");
    }

    /**
     * NEW: Admin chấp nhận đề xuất ngược của seller by productId
     */
    @PostMapping("/admin/accept_counter_offer/{productId}")
    public String acceptCounterOffer(@PathVariable String productId, RedirectAttributes redirectAttributes) {
        try {
            Product product = productRepository.findById(productId);
            if (product == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm");
                return "redirect:/admin/products";
            }

            // Tìm commission history mới nhất có counter offer
            List<CommissionHistory> histories = commissionHistoryRepository
                    .findByProductOrderByRequestTimeDesc(product);
            CommissionHistory latestCounterOffer = histories.stream()
                    .filter(h -> "COUNTER_OFFER".equals(h.getResponseStatus()))
                    .findFirst()
                    .orElse(null);

            if (latestCounterOffer == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy đề xuất ngược");
                return "redirect:/admin/product_detail/" + productId;
            }

            // Cập nhật product commission percentage theo counter offer
            product.setCommissionPercentage(latestCounterOffer.getCounterOfferPercentage());
            product.setStatus("COMMISSION_ACCEPTED");
            product.setCommissionApproved(true);
            productRepository.save(product);

            // Cập nhật commission history
            latestCounterOffer.setFinalApprovalStatus("APPROVED");
            latestCounterOffer.setAdminFinalApproval(LocalDateTime.now());
            commissionHistoryRepository.save(latestCounterOffer);

            redirectAttributes.addFlashAttribute("success", "Đã chấp nhận đề xuất ngược của người bán");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }

        return "redirect:/admin/product_detail/" + productId;
    }

    /**
     * NEW: Admin đề xuất ngược lại
     */
    @PostMapping("/admin/counter_offer_back/{productId}")
    public String counterOfferBack(@PathVariable String productId,
            @RequestParam("newCommissionPercentage") Double newCommissionPercentage,
            @RequestParam(value = "adminNote", required = false) String adminNote,
            RedirectAttributes redirectAttributes) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Account account = accountRepository.findByUsername(authentication.getName());
            User admin = userRepository.findByAccount(account);

            Product product = productRepository.findById(productId);
            if (product == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm");
                return "redirect:/admin/products";
            }

            // Validate input
            if (newCommissionPercentage == null || newCommissionPercentage < 0 || newCommissionPercentage > 100) {
                redirectAttributes.addFlashAttribute("error", "Phần trăm hoa hồng không hợp lệ (0-100%)");
                return "redirect:/admin/product_detail/" + productId;
            }

            // Deactivate previous commission requests
            List<CommissionHistory> activeRequests = commissionHistoryRepository
                    .findByProductAndIsActiveTrue(product);
            for (CommissionHistory request : activeRequests) {
                request.setIsActive(false);
                commissionHistoryRepository.save(request);
            }

            // Tạo commission history mới cho counter offer từ admin
            CommissionHistory newHistory = new CommissionHistory();
            newHistory.setProduct(product);
            newHistory.setRequestedBy(admin);
            newHistory.setCommissionPercentage(newCommissionPercentage);
            newHistory.setAdminNote(adminNote != null ? adminNote : "Admin đề xuất ngược lại");
            newHistory.setRequestTime(LocalDateTime.now());
            newHistory.setResponseStatus("PENDING"); // Chờ seller phản hồi
            newHistory.setIsActive(true);

            commissionHistoryRepository.save(newHistory);

            // Cập nhật product status về COMMISSION_PENDING
            product.setStatus("COMMISSION_PENDING");
            product.setCommissionPercentage(newCommissionPercentage);
            productRepository.save(product);

            redirectAttributes.addFlashAttribute("success",
                    "Đã gửi đề xuất ngược lại " + newCommissionPercentage + "% cho người bán");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }

        return "redirect:/admin/product_detail/" + productId;
    }

    /**
     * NEW: Admin từ chối đề xuất ngược
     */
    @PostMapping("/admin/reject_counter_offer/{productId}")
    public String rejectCounterOffer(@PathVariable String productId, RedirectAttributes redirectAttributes) {
        try {
            Product product = productRepository.findById(productId);
            if (product == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm");
                return "redirect:/admin/products";
            }

            // Tìm commission history mới nhất có counter offer
            List<CommissionHistory> histories = commissionHistoryRepository
                    .findByProductOrderByRequestTimeDesc(product);
            CommissionHistory latestCounterOffer = histories.stream()
                    .filter(h -> "COUNTER_OFFER".equals(h.getResponseStatus()))
                    .findFirst()
                    .orElse(null);

            if (latestCounterOffer != null) {
                // Cập nhật commission history
                latestCounterOffer.setFinalApprovalStatus("REJECTED");
                latestCounterOffer.setAdminFinalApproval(LocalDateTime.now());
                commissionHistoryRepository.save(latestCounterOffer);
            }

            // Cập nhật product status
            product.setStatus("COMMISSION_REJECTED");
            productRepository.save(product);

            redirectAttributes.addFlashAttribute("success", "Đã từ chối đề xuất ngược của người bán");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }

        return "redirect:/admin/product_detail/" + productId;
    }

    @PostMapping("/admin/final_approve/{id}")
    public String finalApprove(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
        try {
            Product product = productRepository.findById(id);
            if (product != null && "COMMISSION_ACCEPTED".equals(product.getStatus())) {
                // Update product status to SELLING
                product.setStatus("SELLING");
                product.setCommissionApproved(true);
                // THÊM DÒNG NÀY: Set thời gian phê duyệt
                product.setApprovedAt(LocalDateTime.now());
                productRepository.save(product);

                // Update commission history - mark as final approved
                CommissionHistory latestHistory = commissionHistoryRepository
                        .findByProductAndIsActiveTrueAndResponseStatus(product, "ACCEPTED");
                if (latestHistory != null) {
                    latestHistory.setAdminFinalApproval(LocalDateTime.now());
                    latestHistory.setFinalApprovalStatus("APPROVED");
                    commissionHistoryRepository.save(latestHistory);
                }

                redirectAttributes.addFlashAttribute("success",
                        "Đã phê duyệt cuối cùng. Sản phẩm chuyển sang trạng thái bán đấu giá.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }

        return "redirect:/admin/product_detail/" + id;
    }

    // Thêm method này vào AdminController
    @PostMapping("/admin/approve_final_commission/{id}")
    public String approveFinalCommission(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
        try {
            Product product = productRepository.findById(id);
            if (product != null && product.getStatus().equals("COMMISSION_ACCEPTED")) {
                // Update product status to SELLING
                product.setStatus("SELLING");
                product.setCommissionApproved(true);
                // THÊM DÒNG NÀY: Set thời gian phê duyệt
                product.setApprovedAt(LocalDateTime.now());
                productRepository.save(product);

                // Update commission history - mark as final approved
                CommissionHistory latestHistory = commissionHistoryRepository
                        .findByProductAndIsActiveTrueAndResponseStatus(product, "ACCEPTED");
                if (latestHistory != null) {
                    latestHistory.setAdminFinalApproval(LocalDateTime.now());
                    latestHistory.setFinalApprovalStatus("APPROVED");
                    commissionHistoryRepository.save(latestHistory);
                }

                redirectAttributes.addFlashAttribute("success",
                        "Đã phê duyệt cuối cùng. Sản phẩm chuyển sang trạng thái bán đấu giá.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }

        return "redirect:/admin/commission_history/" + id;
    }

    @GetMapping("/admin/commission_history")
    public String viewAllCommissionHistory(Model model,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "fromDate", required = false) String fromDate,
            @RequestParam(value = "toDate", required = false) String toDate) {
        try {
            // Lấy tất cả commission histories
            List<CommissionHistory> allHistories = commissionHistoryRepository.findAll();

            if (allHistories == null) {
                allHistories = new ArrayList<>();
            }

            // Filter theo status nếu có
            if (status != null && !status.isEmpty()) {
                allHistories = allHistories.stream()
                        .filter(h -> status.equals(h.getResponseStatus()))
                        .collect(Collectors.toList());
            }

            // Filter theo ngày nếu có
            if (fromDate != null && !fromDate.isEmpty()) {
                LocalDate from = LocalDate.parse(fromDate);
                allHistories = allHistories.stream()
                        .filter(h -> h.getRequestTime() != null &&
                                !h.getRequestTime().toLocalDate().isBefore(from))
                        .collect(Collectors.toList());
            }

            if (toDate != null && !toDate.isEmpty()) {
                LocalDate to = LocalDate.parse(toDate);
                allHistories = allHistories.stream()
                        .filter(h -> h.getRequestTime() != null &&
                                !h.getRequestTime().toLocalDate().isAfter(to))
                        .collect(Collectors.toList());
            }

            // Group theo product để chỉ hiển thị 1 lần mỗi sản phẩm
            Map<String, CommissionHistory> latestByProduct = new LinkedHashMap<>();

            // Sắp xếp theo thời gian desc trước
            allHistories.sort((h1, h2) -> {
                if (h1.getRequestTime() == null && h2.getRequestTime() == null)
                    return 0;
                if (h1.getRequestTime() == null)
                    return 1;
                if (h2.getRequestTime() == null)
                    return -1;
                return h2.getRequestTime().compareTo(h1.getRequestTime());
            });

            // Lấy commission history có finalApprovalStatus cuối cùng cho mỗi product
            for (CommissionHistory history : allHistories) {
                String productId = history.getProduct().getId();

                // Ưu tiên những history có finalApprovalStatus
                if (!latestByProduct.containsKey(productId)) {
                    latestByProduct.put(productId, history);
                } else {
                    CommissionHistory existing = latestByProduct.get(productId);

                    // Nếu history hiện tại có finalApprovalStatus mà existing không có
                    if (history.getFinalApprovalStatus() != null && existing.getFinalApprovalStatus() == null) {
                        latestByProduct.put(productId, history);
                    }
                    // Nếu cả 2 đều có finalApprovalStatus, lấy cái mới hơn
                    else if (history.getFinalApprovalStatus() != null && existing.getFinalApprovalStatus() != null) {
                        if (history.getRequestTime().isAfter(existing.getRequestTime())) {
                            latestByProduct.put(productId, history);
                        }
                    }
                }
            }

            List<CommissionHistory> uniqueHistories = new ArrayList<>(latestByProduct.values());

            // Tính toán statistics từ TẤT CẢ histories (không phải uniqueHistories)
            List<CommissionHistory> allForStats = commissionHistoryRepository.findAll();

            long pendingCount = allForStats.stream()
                    .filter(h -> "PENDING".equals(h.getResponseStatus()))
                    .count();

            long acceptedCount = allForStats.stream()
                    .filter(h -> "ACCEPTED".equals(h.getResponseStatus()) ||
                            "APPROVED".equals(h.getFinalApprovalStatus()))
                    .count();

            long rejectedCount = allForStats.stream()
                    .filter(h -> "REJECTED".equals(h.getResponseStatus()) ||
                            "REJECTED".equals(h.getFinalApprovalStatus()))
                    .count();

            long counterOfferCount = allForStats.stream()
                    .filter(h -> "COUNTER_OFFER".equals(h.getResponseStatus()))
                    .count();

            model.addAttribute("commissionHistories", uniqueHistories);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", 1);

            // Statistics
            model.addAttribute("totalCount", allForStats.size());
            model.addAttribute("pendingCount", pendingCount);
            model.addAttribute("acceptedCount", acceptedCount);
            model.addAttribute("rejectedCount", rejectedCount);
            model.addAttribute("counterOfferCount", counterOfferCount);

            // Giữ filter parameters
            model.addAttribute("currentStatus", status);
            model.addAttribute("currentFromDate", fromDate);
            model.addAttribute("currentToDate", toDate);

        } catch (Exception e) {
            System.err.println("Error loading commission history: " + e.getMessage());
            e.printStackTrace();

            model.addAttribute("commissionHistories", new ArrayList<>());
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            model.addAttribute("totalCount", 0);
            model.addAttribute("pendingCount", 0);
            model.addAttribute("acceptedCount", 0);
            model.addAttribute("rejectedCount", 0);
            model.addAttribute("counterOfferCount", 0);
            model.addAttribute("error", "Có lỗi xảy ra khi tải lịch sử hoa hồng: " + e.getMessage());
        }

        return "admin/commission_history";
    }

    // Payment Request Management
    @GetMapping("/admin/payment-requests")
    public String paymentRequests(Model model) {
        List<PaymentRequest> paymentRequests = paymentRequestRepository.findAllByOrderByRequestTimeDesc();

        // Count by status for statistics
        long pendingCount = paymentRequests.stream()
                .filter(pr -> pr.getPaymentStatus() == PaymentRequest.PaymentStatus.PENDING)
                .count();
        long confirmedCount = paymentRequests.stream()
                .filter(pr -> pr.getPaymentStatus() == PaymentRequest.PaymentStatus.CONFIRMED)
                .count();
        long rejectedCount = paymentRequests.stream()
                .filter(pr -> pr.getPaymentStatus() == PaymentRequest.PaymentStatus.REJECTED)
                .count();

        model.addAttribute("paymentRequests", paymentRequests);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("confirmedCount", confirmedCount);
        model.addAttribute("rejectedCount", rejectedCount);
        model.addAttribute("totalCount", paymentRequests.size());

        return "admin/payment_requests";
    }

    @GetMapping("/admin/payment-requests/{requestId}")
    public String paymentRequestDetail(@PathVariable("requestId") String requestId, Model model) {
        PaymentRequest paymentRequest = paymentRequestRepository.findById(requestId).orElse(null);
        if (paymentRequest == null) {
            return "redirect:/admin/payment-requests";
        }
        model.addAttribute("paymentRequest", paymentRequest);
        return "admin/payment_request_detail";
    }

    @PostMapping("/admin/payment-requests/{requestId}/approve")
    public String approvePaymentRequest(@PathVariable("requestId") String requestId,
            @RequestParam("adminNote") String adminNote,
            RedirectAttributes redirectAttributes) {
        try {
            PaymentRequest paymentRequest = paymentRequestRepository.findById(requestId).orElse(null);
            if (paymentRequest == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu thanh toán");
                return "redirect:/admin/payment-requests";
            }

            // Get current admin
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Account account = accountRepository.findByUsername(authentication.getName());
            User admin = userRepository.findByAccount(account);

            // Update payment request
            paymentRequest.setPaymentStatus(PaymentRequest.PaymentStatus.CONFIRMED);
            paymentRequest.setAdminNote(adminNote);
            paymentRequest.setProcessedTime(LocalDateTime.now());
            paymentRequest.setProcessedBy(admin);

            paymentRequestRepository.save(paymentRequest);

            redirectAttributes.addFlashAttribute("success", "Đã xác nhận thanh toán thành công");
            return "redirect:/admin/payment-requests";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
            return "redirect:/admin/payment-requests";
        }
    }

    @PostMapping("/admin/payment-requests/{requestId}/reject")
    public String rejectPaymentRequest(@PathVariable("requestId") String requestId,
            @RequestParam("adminNote") String adminNote,
            RedirectAttributes redirectAttributes) {
        try {
            PaymentRequest paymentRequest = paymentRequestRepository.findById(requestId).orElse(null);
            if (paymentRequest == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy yêu cầu thanh toán");
                return "redirect:/admin/payment-requests";
            }

            // Get current admin
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Account account = accountRepository.findByUsername(authentication.getName());
            User admin = userRepository.findByAccount(account);

            // Update payment request
            paymentRequest.setPaymentStatus(PaymentRequest.PaymentStatus.REJECTED);
            paymentRequest.setAdminNote(adminNote);
            paymentRequest.setProcessedTime(LocalDateTime.now());
            paymentRequest.setProcessedBy(admin);

            paymentRequestRepository.save(paymentRequest);

            redirectAttributes.addFlashAttribute("success", "Đã từ chối yêu cầu thanh toán");
            return "redirect:/admin/payment-requests";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
            return "redirect:/admin/payment-requests";
        }
    }

    // Unpaid Assets Management
    @GetMapping("/admin/unpaid-assets")
    public String unpaidAssets(Model model) {
        try {
            List<UnpaidAssetDTO> unpaidAssets = findUnpaidAssets();

            // Phân loại theo mức độ khẩn cấp
            long overdueCount = unpaidAssets.stream().filter(UnpaidAssetDTO::isOverdue).count();
            long urgentCount = unpaidAssets.stream().filter(UnpaidAssetDTO::isUrgent).count();

            model.addAttribute("unpaidAssets", unpaidAssets);
            model.addAttribute("totalCount", unpaidAssets.size());
            model.addAttribute("overdueCount", overdueCount);
            model.addAttribute("urgentCount", urgentCount);

            return "admin/unpaid_assets";

        } catch (Exception e) {
            logger.error("Error loading unpaid assets: ", e);
            model.addAttribute("error", "Có lỗi xảy ra khi tải dữ liệu: " + e.getMessage());
            return "admin/unpaid_assets";
        }
    }

    @PostMapping("/admin/unpaid-assets/{productId}/transfer")
    public String transferToNextBidder(@PathVariable("productId") String productId,
            @RequestParam("reason") String reason,
            RedirectAttributes redirectAttributes) {
        try {
            // Lấy thông tin admin hiện tại
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Account account = accountRepository.findByUsername(authentication.getName());
            User admin = userRepository.findByAccount(account);

            if (admin == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy thông tin admin");
                return "redirect:/admin/unpaid-assets";
            }

            Product product = productRepository.findById(productId);
            if (product == null) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm");
                return "redirect:/admin/unpaid-assets";
            }

            // Lấy tất cả auction details của sản phẩm này
            List<Auction_Detail> allBidders = auctionRepository
                    .findAll()
                    .stream()
                    .filter(auction -> auction.getProduct().equals(productId))
                    .sorted((a, b) -> Double.compare(b.getPrice(), a.getPrice())) // Sắp xếp giá cao xuống thấp
                    .collect(Collectors.toList());

            if (allBidders.size() < 2) {
                redirectAttributes.addFlashAttribute("error", "Không đủ người đấu giá để chuyển đổi");
                return "redirect:/admin/unpaid-assets";
            }

            // Kiểm tra số lần đã transfer
            List<WinnerTransfer> transferHistory = winnerTransferRepository
                    .findByProductIdOrderByTransferTimeDesc(productId);
            int transferCount = transferHistory.size();

            if (transferCount >= allBidders.size() - 1) {
                redirectAttributes.addFlashAttribute("error", "Đã hết người đấu giá để chuyển đổi");
                return "redirect:/admin/unpaid-assets";
            }

            // Lấy winner hiện tại và winner mới
            Auction_Detail currentWinner = allBidders.get(transferCount); // Winner hiện tại
            Auction_Detail newWinner = allBidders.get(transferCount + 1); // Winner mới

            // Tạo bản ghi transfer
            WinnerTransfer transfer = new WinnerTransfer();
            transfer.setProduct(product);
            // Tìm user theo tên
            User originalWinnerUser = userRepository.findAll().stream()
                    .filter(u -> u.getName().equals(currentWinner.getUser()))
                    .findFirst().orElse(null);
            User newWinnerUser = userRepository.findAll().stream()
                    .filter(u -> u.getName().equals(newWinner.getUser()))
                    .findFirst().orElse(null);

            transfer.setOriginalWinner(originalWinnerUser);
            transfer.setNewWinner(newWinnerUser);
            transfer.setOriginalPrice(currentWinner.getPrice());
            transfer.setNewPrice(newWinner.getPrice());
            transfer.setTransferReason(reason);
            transfer.setTransferTime(LocalDateTime.now());
            transfer.setTransferredBy(admin);
            transfer.setTransferOrder(transferCount + 1);

            winnerTransferRepository.save(transfer);

            // Hủy payment request cũ nếu có
            paymentRequestRepository.findByProductId(productId).ifPresent(pr -> {
                pr.setPaymentStatus(PaymentRequest.PaymentStatus.REJECTED);
                pr.setAdminNote("Đã chuyển sản phẩm cho người đấu giá tiếp theo: " + reason);
                pr.setProcessedTime(LocalDateTime.now());
                pr.setProcessedBy(admin);
                paymentRequestRepository.save(pr);
            });

            // Không tự động tạo payment request cho người thắng mới
            // Để người thắng mới phải tự tạo yêu cầu thanh toán (trạng thái "Chưa thanh
            // toán")
            logger.info("Winner transferred from " +
                    (originalWinnerUser != null ? originalWinnerUser.getName() : "unknown") +
                    " to " + (newWinnerUser != null ? newWinnerUser.getName() : "unknown") +
                    " with price: " + newWinner.getPrice() +
                    ". New winner needs to create payment request manually.");

            redirectAttributes.addFlashAttribute("success",
                    "Đã chuyển sản phẩm '" + product.getName() + "' từ " + currentWinner.getUser() +
                            " cho " + newWinner.getUser() + " với giá " +
                            String.format("%,.0f", newWinner.getPrice()) + " VNĐ");

            return "redirect:/admin/unpaid-assets";

        } catch (Exception e) {
            logger.error("Error transferring product: ", e);
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
            return "redirect:/admin/unpaid-assets";
        }
    }

    @GetMapping("/admin/unpaid-assets/{productId}")
    public String unpaidAssetDetail(@PathVariable("productId") String productId, Model model) {
        try {
            Product product = productRepository.findById(productId);
            if (product == null) {
                return "redirect:/admin/unpaid-assets";
            }

            // Lấy tất cả bidders
            List<Auction_Detail> allBidders = auctionRepository
                    .findAll()
                    .stream()
                    .filter(auction -> auction.getProduct().equals(productId))
                    .sorted((a, b) -> Double.compare(b.getPrice(), a.getPrice()))
                    .collect(Collectors.toList());

            // Lấy transfer history
            List<WinnerTransfer> transferHistory = winnerTransferRepository
                    .findByProductIdOrderByTransferTimeDesc(productId);

            // Lấy payment request hiện tại
            PaymentRequest paymentRequest = paymentRequestRepository.findByProductId(productId).orElse(null);

            // Tạo DTO
            UnpaidAssetDTO assetDTO = new UnpaidAssetDTO(product,
                    allBidders.isEmpty() ? null : allBidders.get(transferHistory.size()),
                    allBidders);
            assetDTO.setTransferHistory(transferHistory);
            assetDTO.setPaymentRequest(paymentRequest);

            model.addAttribute("asset", assetDTO);
            return "admin/unpaid_asset_detail";

        } catch (Exception e) {
            logger.error("Error loading unpaid asset detail: ", e);
            return "redirect:/admin/unpaid-assets";
        }
    }

    private List<UnpaidAssetDTO> findUnpaidAssets() {
        List<UnpaidAssetDTO> unpaidAssets = new ArrayList<>();

        // Tìm tất cả sản phẩm đã SOLD
        List<Product> soldProducts = productRepository.findAll()
                .stream()
                .filter(p -> "SOLD".equals(p.getStatus()))
                .collect(Collectors.toList());

        for (Product product : soldProducts) {
            // Lấy tất cả auction details cho sản phẩm này
            List<Auction_Detail> allBidders = auctionRepository
                    .findAll()
                    .stream()
                    .filter(auction -> auction.getProduct().equals(product.getId()))
                    .sorted((a, b) -> Double.compare(b.getPrice(), a.getPrice())) // Sắp xếp theo giá cao xuống thấp
                    .collect(Collectors.toList());

            if (allBidders.isEmpty())
                continue;

            // Lấy transfer history để xác định winner hiện tại
            List<WinnerTransfer> transferHistory = winnerTransferRepository
                    .findByProductIdOrderByTransferTimeDesc(product.getId());
            int currentWinnerIndex = transferHistory.size(); // 0 = original winner, 1 = first transfer, etc.

            if (currentWinnerIndex >= allBidders.size())
                continue; // Hết người để chuyển

            Auction_Detail currentWinner = allBidders.get(currentWinnerIndex);

            // Kiểm tra payment request
            PaymentRequest paymentRequest = paymentRequestRepository.findByProductId(product.getId()).orElse(null);

            boolean shouldInclude = false;

            if (paymentRequest == null) {
                // Chưa có payment request nào -> chưa thanh toán
                shouldInclude = true;
            } else if (paymentRequest.getPaymentStatus() == PaymentRequest.PaymentStatus.REJECTED) {
                // Payment request bị từ chối -> chưa thanh toán
                shouldInclude = true;
            } else if (paymentRequest.getPaymentStatus() == PaymentRequest.PaymentStatus.PENDING) {
                // Đang chờ xử lý nhưng đã quá lâu (> 7 ngày)
                long daysPending = java.time.Duration.between(paymentRequest.getRequestTime(), LocalDateTime.now())
                        .toDays();
                if (daysPending > 7) {
                    shouldInclude = true;
                }
            }
            // CONFIRMED không bao gồm vì đã thanh toán thành công

            if (shouldInclude) {
                UnpaidAssetDTO dto = new UnpaidAssetDTO(product, currentWinner, allBidders);
                dto.setTransferHistory(transferHistory);
                dto.setPaymentRequest(paymentRequest);
                unpaidAssets.add(dto);
            }
        }

        // Sắp xếp theo mức độ khẩn cấp (urgent trước, sau đó overdue, cuối cùng là
        // normal)
        unpaidAssets.sort((a, b) -> {
            if (a.isUrgent() && !b.isUrgent())
                return -1;
            if (!a.isUrgent() && b.isUrgent())
                return 1;
            if (a.isOverdue() && !b.isOverdue())
                return -1;
            if (!a.isOverdue() && b.isOverdue())
                return 1;
            return Long.compare(b.getDaysSinceAuctionEnd(), a.getDaysSinceAuctionEnd());
        });

        return unpaidAssets;
    }
}