package vn.ptithcm.e22.myauction.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.ptithcm.e22.myauction.config.ValidPassword;

import javax.validation.Valid;

import org.hibernate.annotations.GenericGenerator;

@Entity // dùng để khai báo với Spring Boot rằng đây là 1 entity biểu diễn table trong
        // db
@Data // annotation này sẽ tự động khai báo getter và setter cho class
@AllArgsConstructor // dùng để khai báo constructor với tất cả các properties
@NoArgsConstructor // dùng để khai báo constructor rỗng không có param
@Table(name = "user")
public class User {
    @Id
    @GenericGenerator(name = "user_id", strategy = "vn.ptithcm.e22.myauction.utils.CustomUserIdGenerator")
    @GeneratedValue(generator = "user_id")
    @Column(name = "user_id")
    private String id;
    @Column(name = "user_name")
    @NotEmpty(message = "Tên không được bỏ trống")
    private String name;
    @Column(name = "user_gender")
    private String gender;
    @Column(name = "user_address")
    private String address;
    @Column(name = "user_phone")
    @NotEmpty(message = "Số điện thoại không được bỏ trống")
    private String phone;
    @Column(name = "user_bankaccount")
    @NotEmpty(message = "Tài khoản ngân hàng không được bỏ trống")
    private String bankAccount;
    @Column(name = "user_email")
    @NotEmpty(message = "Email không được bỏ trống")
    private String email;
    @Column(name = "user_cccd", length = 20)
    @NotEmpty(message = "Căn cước công dân không được bỏ trống")
    private String cccd;
    @Column(name = "user_status")
    private String status;
    // Removed username and password - these are in Account entity

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_account_id")
    @Valid
    private Account account;
}
