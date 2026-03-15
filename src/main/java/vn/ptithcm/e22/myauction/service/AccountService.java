package vn.ptithcm.e22.myauction.service;

import java.util.List;

import vn.ptithcm.e22.myauction.dto.AccountDTO;
import vn.ptithcm.e22.myauction.entity.Account;

public interface AccountService {
    // void saveAccount(AccountDTO accountDTO, UserDTO userDTO);
    void saveAccount(AccountDTO accountDTO);

    Account findByUsername(String username);

    List<AccountDTO> findAllAccounts();

    // Forgot password methods
    Account findByEmail(String email);

    void createPasswordResetToken(Account account, String token);

    boolean validatePasswordResetToken(String token);

    Account findByResetToken(String token);

    void updatePassword(Account account, String newPassword);
}
