package vn.ptithcm.e22.myauction.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.entity.Role;
import vn.ptithcm.e22.myauction.repository.AccountRepository;

import java.util.Arrays;

@Service
public class CustomAccountDetailsService implements UserDetailsService {

    private AccountRepository accountRepository;

    public CustomAccountDetailsService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountRepository.findByUsername(username);

        if (account != null) {
            String roleName = account.getRole() != null ? account.getRole().getName() : "ROLE_CLIENT";
            return new org.springframework.security.core.userdetails.User(account.getUsername(),
                    account.getPassword(),
                    Arrays.asList(new SimpleGrantedAuthority(roleName)));
        } else {
            throw new UsernameNotFoundException("Invalid username or password.");
        }
    }


}
