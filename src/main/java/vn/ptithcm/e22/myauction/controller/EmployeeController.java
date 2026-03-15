package vn.ptithcm.e22.myauction.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.User;
import vn.ptithcm.e22.myauction.repository.AccountRepository;
import vn.ptithcm.e22.myauction.repository.ProductRepository;
import vn.ptithcm.e22.myauction.repository.UserRepository;

@Controller
public class EmployeeController {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    AccountRepository accountRepository;

    @GetMapping("/employee/clients")
    public String listClient(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "/employee/clients";
    }

    // Danh sách sản phẩm
    @GetMapping("/employee/products")
    public String getProducts(Model model) {

        List<Product> products = productRepository.findAll();

        model.addAttribute("products", products);
        return "/employee/products";
    }

    // Hiển thị thông tin chi tiết sản phẩm
    @GetMapping(value = "/employee/product_detail/{id}")
    public String showProductDetail(@PathVariable("id") String id, Model model) {
        // TODO: process GET request
        model.addAttribute("product", productRepository.findById(id));
        return "/employee/product_detail";
    }

}
