package vn.ptithcm.e22.myauction.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.entity.User;
import vn.ptithcm.e22.myauction.utils.CustomUserIdGenerator;

public interface UserRepository extends JpaRepository<User, CustomUserIdGenerator> {
    User findById(String id);

    List<User> findAll();

    User findByAccount(Account account);

    User findByEmail(String email);
}
