package vn.ptithcm.e22.myauction.dto;

import javax.validation.Valid;
import javax.validation.constraints.Pattern;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.ptithcm.e22.myauction.config.ValidPassword;
import vn.ptithcm.e22.myauction.entity.Account;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private String id;
    @NotEmpty(message = "Tên không được bỏ trống")
    private String name;
    private String gender;
    private String address;
    @NotEmpty(message = "Số điện thoại không được bỏ trống")
    private String phone;
    @NotEmpty(message = "Tài khoản ngân hàng không được bỏ trống")
    private String bankAccount;
    @NotEmpty(message = "Email không được bỏ trống")
    private String email;
    @NotEmpty(message = "Căn cước công dân không được bỏ trống")
    private String cccd;
    private String status;
    @NotEmpty(message = "Tên tài khoản không được bỏ trống")
    private String username;
    @NotEmpty(message = "Password không được bỏ trống")
    @ValidPassword
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", message = "Mật khẩu ít nhất 8 ký tự, \n1 ký tự hoa, \n1 ký tự thường, \n1 ký tự số, \n1 ký tự đặc biệt")
    private String password;
    @Valid
    private Account account;
}
