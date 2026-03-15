package vn.ptithcm.e22.myauction.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.ptithcm.e22.myauction.entity.Product;
import vn.ptithcm.e22.myauction.entity.User;
import vn.ptithcm.e22.myauction.utils.CustomProductIdGenerator;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, CustomProductIdGenerator> {
    Product findByName(String name);
    Product findById(String id);
    List<Product> findByNameContaining(String name);
    List<Product> findBySeller(User seller);
    List<Product> findBySellerAndStatus(User seller, String status);
    List<Product> findBySellerOrderByCreatedDateDesc(User seller);
}