package vn.ptithcm.e22.myauction.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.ptithcm.e22.myauction.dto.UserDTO;
import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.entity.Role;
import vn.ptithcm.e22.myauction.entity.User;
import vn.ptithcm.e22.myauction.repository.AccountRepository;
import vn.ptithcm.e22.myauction.repository.RoleRepository;
import vn.ptithcm.e22.myauction.repository.UserRepository;
import vn.ptithcm.e22.myauction.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private UserRepository userRepository;
    private AccountRepository accountRepository;
    private RoleRepository roleRepository;
    private PasswordEncoder passwordEncoder;

    public UserServiceImpl(AccountRepository accountRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void saveUser(UserDTO userDTO) {
        System.out.println("=== SAVE USER DEBUG ===");
        System.out.println("Username: " + userDTO.getUsername());
        System.out.println("Name: " + userDTO.getName());
        System.out.println("Email: " + userDTO.getEmail());
        
        Account account = new Account();
        User user = new User();

        try {
            // Tạo Account trước
            account.setUsername(userDTO.getUsername());
            account.setPassword(passwordEncoder.encode(userDTO.getPassword()));
            Role role = roleRepository.findByName("ROLE_CLIENT");
            if (role == null) {
                role = createRoles();
            }
            account.setRole(role);
            accountRepository.save(account);
            System.out.println("Account saved with ID: " + account.getId());

            // Tạo User và liên kết với Account
            user.setName(userDTO.getName());
            user.setGender(userDTO.getGender());
            user.setAddress(userDTO.getAddress());
            user.setPhone(userDTO.getPhone());
            user.setBankAccount(userDTO.getBankAccount());
            user.setEmail(userDTO.getEmail());
            user.setCccd(userDTO.getCccd());
            user.setStatus("ACTIVATED"); // Default = ACTIVATED
            user.setAccount(account); // Liên kết với Account vừa tạo
            userRepository.save(user);
            System.out.println("User saved with ID: " + user.getId());
            System.out.println("=== SAVE USER SUCCESS ===");
            
        } catch (Exception e) {
            System.out.println("ERROR in saveUser: " + e.getMessage());
            e.printStackTrace();
            throw e; // Re-throw để controller có thể catch
        }
    }

    @Override
    public List<UserDTO> findAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map((user) -> convertEntityToDto(user))
                .collect(Collectors.toList());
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

    private UserDTO convertEntityToDto(User user) {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setName(user.getName());
        userDTO.setGender(user.getGender());
        userDTO.setAddress(user.getAddress());
        userDTO.setPhone(user.getPhone());
        userDTO.setBankAccount(user.getBankAccount());
        userDTO.setEmail(user.getEmail());
        userDTO.setCccd(user.getCccd());
        userDTO.setStatus(user.getStatus());
        userDTO.setAccount(user.getAccount());
        // Username and password are in Account entity, not User
        if (user.getAccount() != null) {
            userDTO.setUsername(user.getAccount().getUsername());
            userDTO.setPassword(user.getAccount().getPassword());
        }
        return userDTO;
    }
}
