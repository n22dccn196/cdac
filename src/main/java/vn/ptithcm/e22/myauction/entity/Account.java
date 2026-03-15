package vn.ptithcm.e22.myauction.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.ptithcm.e22.myauction.config.ValidPassword;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

import org.hibernate.annotations.GenericGenerator;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "account")
public class Account {
    // private static final long serialVersionUID = 1L;

    @Id
    @GenericGenerator(name = "account_id", strategy = "vn.ptithcm.e22.myauction.utils.CustomAccountIdGenerator")
    @GeneratedValue(generator = "account_id")
    @Column(name = "account_id", unique = true)
    private String id;

    @Column(name = "account_username", unique = true)
    @NotEmpty(message = "Tên tài khoản không được bỏ trống")
    private String username;

    @Column(name = "account_password")
    @NotEmpty(message = "Mật khẩu không được bỏ trống")
    @ValidPassword
    private String password;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "account_role_id")
    private Role role;

    @Column(name = "reset_token")
    private String resetToken;

    @Column(name = "reset_token_expiry")
    private LocalDateTime resetTokenExpiry;

}
