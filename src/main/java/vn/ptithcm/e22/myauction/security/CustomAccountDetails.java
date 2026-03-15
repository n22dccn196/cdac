package vn.ptithcm.e22.myauction.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.AllArgsConstructor;
import lombok.Data;
import vn.ptithcm.e22.myauction.entity.Account;

import java.util.Collection;
import java.util.List;
import java.util.Arrays;

@Data
@AllArgsConstructor
public class CustomAccountDetails implements UserDetails {
    private String name;
    private String password;
    private List<GrantedAuthority> authorities;
    private String id;

    public CustomAccountDetails(Account account) {
        name = account.getUsername();
        password = account.getPassword();
        id = account.getId();
        String roleName = account.getRole() != null ? account.getRole().getName() : "ROLE_CLIENT";
        authorities = Arrays.asList(new SimpleGrantedAuthority(roleName));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return name;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public String getId() {
        return id;
    }
}
