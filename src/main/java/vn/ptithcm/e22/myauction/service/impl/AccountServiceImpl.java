package vn.ptithcm.e22.myauction.service.impl;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import vn.ptithcm.e22.myauction.dto.AccountDTO;
import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.entity.Role;
import vn.ptithcm.e22.myauction.repository.AccountRepository;
import vn.ptithcm.e22.myauction.repository.RoleRepository;
import vn.ptithcm.e22.myauction.repository.UserRepository;
import vn.ptithcm.e22.myauction.service.AccountService;

@Service
public class AccountServiceImpl implements AccountService {

    private AccountRepository accountRepository;
    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private PasswordEncoder passwordEncoder;

    public AccountServiceImpl(AccountRepository accountRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // @Override
    // public void saveAccount(AccountDTO accountDTO, UserDTO userDTO) {
    // Account account = new Account();
    // User user = new User();

    // // User
    // user.setName(userDTO.getName());
    // user.setGender(userDTO.getGender());
    // user.setAddress(userDTO.getAddress());
    // user.setPhone(userDTO.getPhone());
    // user.setBankAccount(userDTO.getBankAccount());
    // user.setEmail(userDTO.getEmail());
    // user.setCccd(userDTO.getCccd());
    // user.setStatus(userDTO.getStatus());
    // user.setAccount(userDTO.getAccount());

    // // Account
    // // System.out.println("\n======================\n" + accountDTO.getPassword()
    // +
    // // "\n");
    // account.setUsername(accountDTO.getUsername());
    // account.setPassword(passwordEncoder.encode(accountDTO.getPassword()));
    // Role role = roleRepository.findByName("ROLE_CLIENT");
    // if (role == null) {
    // role = createRoles();
    // }
    // account.setRoles(Arrays.asList(role));

    // accountRepository.save(account);
    // user.setAccount(account);
    // user.setStatus("ACTIVATED"); // Default = ACTIVATED
    // userRepository.save(user);
    // }

    @Override
    public void saveAccount(AccountDTO accountDTO) {

    }

    @Override
    public Account findByUsername(String username) {
        return accountRepository.findByUsername(username);
    }

    @Override
    public List<AccountDTO> findAllAccounts() {
        List<Account> accounts = accountRepository.findAll();
        return accounts.stream().map((account) -> convertEntityToDto(account))
                .collect(Collectors.toList());
    }

    private AccountDTO convertEntityToDto(Account account) {
        AccountDTO accountDTO = new AccountDTO();
        // String[] name = account.getUsername().split(" ");
        // accountDTO.setFirstName(name[0]);
        // accountDTO.setLastName(name[1]);
        accountDTO.setId(account.getId());
        accountDTO.setUsername(account.getUsername());
        accountDTO.setPassword(account.getPassword());
        return accountDTO;
    }

    private Role createRoles() {
        Role role = new Role();
        role.setName("ROLE_ADMIN");
        Role role2 = new Role();
        role2.setName("ROLE_EMPLOYEE");
        Role role3 = new Role();
        role3.setName("ROLE_CLIENT");

        roleRepository.save(role2);
        roleRepository.save(role3);

        return roleRepository.save(role);
    }

    @Override
    public Account findByEmail(String email) {
        return userRepository.findByEmail(email).getAccount();
    }

    @Override
    public void createPasswordResetToken(Account account, String token) {
        account.setResetToken(token);
        account.setResetTokenExpiry(LocalDateTime.now().plusMinutes(15)); // Token expires in 15 minutes
        accountRepository.save(account);
    }

    @Override
    public boolean validatePasswordResetToken(String token) {
        Account account = accountRepository.findByResetToken(token);
        if (account == null) {
            return false;
        }

        LocalDateTime expiry = account.getResetTokenExpiry();
        return expiry != null && LocalDateTime.now().isBefore(expiry);
    }

    @Override
    public Account findByResetToken(String token) {
        return accountRepository.findByResetToken(token);
    }

    @Override
    public void updatePassword(Account account, String newPassword) {
        account.setPassword(passwordEncoder.encode(newPassword));
        account.setResetToken(null); // Clear reset token after use
        account.setResetTokenExpiry(null);
        accountRepository.save(account);
    }
}
