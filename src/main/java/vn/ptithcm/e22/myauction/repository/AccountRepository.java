package vn.ptithcm.e22.myauction.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.utils.CustomAccountIdGenerator;

public interface AccountRepository extends JpaRepository<Account, CustomAccountIdGenerator> {
    Account findByUsername(String username);

    Account findByResetToken(String resetToken);
}
