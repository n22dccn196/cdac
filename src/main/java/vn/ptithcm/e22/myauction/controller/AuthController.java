package vn.ptithcm.e22.myauction.controller;

import jakarta.validation.Valid;

import org.passay.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.UUID;

import vn.ptithcm.e22.myauction.dto.UserDTO;
import vn.ptithcm.e22.myauction.entity.Account;
import vn.ptithcm.e22.myauction.service.AccountService;
import vn.ptithcm.e22.myauction.service.UserService;
import vn.ptithcm.e22.myauction.service.EmailService;

@Controller
public class AuthController {

    private AccountService accountService;

    private UserService userService;

    private EmailService emailService;

    public AuthController(AccountService accountService, UserService userService, EmailService emailService) {
        this.accountService = accountService;
        this.userService = userService;
        this.emailService = emailService;
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        // System.out.println("Hello");
        // String hidden = genCaptcha();
        // model.addAttribute("hiddenCaptcha", "hidden");
        return "login";
    }

    // @GetMapping("/processing")
    // public String processLogin() {
    // return "/processing";
    // }

    // @PostMapping("/processing")
    // public String processLoginPost() {
    // return "/processing";
    // }

    // handler method to handle user registration request
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        UserDTO user = new UserDTO();
        user.setAccount(new Account());

        model.addAttribute("user", user);
        return "register";
    }

    // handler method to handle register user form submit request
    @PostMapping("/register/save")
    public String registration(@Valid @ModelAttribute("user") UserDTO user,
            BindingResult result,
            Model model) {

        // System.out.println("\n=========== AUTH\n" + account.getPassword() + "\n");
        Account existing = accountService.findByUsername(user.getUsername());
        if (existing != null) {
            result.rejectValue("username", null, "Tài khoản này đã tồn tại");
        }

        PasswordValidator validator = new PasswordValidator(
                // length between 8 and 50 characters
                new LengthRule(8, 50),

                // at least one upper-case character
                new CharacterRule(EnglishCharacterData.UpperCase, 1),

                // at least one lower-case character
                new CharacterRule(EnglishCharacterData.LowerCase, 1),

                // at least one digit character
                new CharacterRule(EnglishCharacterData.Digit, 1),

                // at least one symbol (special character)
                new CharacterRule(EnglishCharacterData.Special, 1),

                // define some illegal sequences that will fail when >= 3 chars long
                // alphabetical is of the form 'abcde', numerical is '345', qwery is 'asd'
                // the false parameter indicates that wrapped sequences are allowed; e.g.
                // 'xyzabc'
                new IllegalSequenceRule(EnglishSequenceData.Alphabetical, 3, false),
                new IllegalSequenceRule(EnglishSequenceData.Numerical, 3, false),
                new IllegalSequenceRule(EnglishSequenceData.USQwerty, 3, false),

                // no whitespace
                new WhitespaceRule());

        RuleResult myResult = validator.validate(new PasswordData(user.getPassword()));
        if (myResult.isValid()) {
            try {
                System.out.println("=== REGISTRATION DEBUG ===");
                System.out.println("Username: " + user.getUsername());
                System.out.println("Name: " + user.getName());
                System.out.println("Email: " + user.getEmail());
                System.out.println("========================");
                
                userService.saveUser(user);
                System.out.println("User saved successfully!");
                return "redirect:/register?success";
            } catch (Exception e) {
                System.out.println("ERROR saving user: " + e.getMessage());
                e.printStackTrace();
                result.rejectValue("username", null, "Có lỗi xảy ra khi tạo tài khoản. Vui lòng thử lại.");
                return "/register";
            }
        }
        if (result.hasErrors()) {
            System.out.println(result.getFieldErrors());
            result.rejectValue("password", null,
                    "Mật khẩu ít nhất 8 ký tự, 1 ký tự hoa, 1 ký tự thường, 1 ký tự số, 1 ký tự đặc biệt, không chứa ký tự liền kề");
            return "/register";
        }
        result.rejectValue("password", null,
                "Mật khẩu ít nhất 8 ký tự, 1 ký tự hoa, 1 ký tự thường, 1 ký tự số, 1 ký tự đặc biệt, không chứa ký tự liền kề");
        return "/register";

        // userService.saveUser(user);
        // return "redirect:/register?success";
    }

    // Forgot Password endpoints
    @GetMapping("/forgot-password")
    public String showForgotPasswordForm(Model model) {
        // Khởi tạo giá trị mặc định để tránh lỗi null trong template
        model.addAttribute("showVerificationForm", false);
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, Model model) {
        try {
            // Tìm account theo email
            Account account = accountService.findByEmail(email);
            if (account != null) {
                // Tạo mã xác nhận 6 số
                String verificationCode = emailService.generateVerificationCode();

                // Lưu mã xác nhận vào resetToken (sử dụng lại logic hiện tại)
                accountService.createPasswordResetToken(account, verificationCode);

                // Sử dụng username làm tên hiển thị trong email
                String userName = account.getUsername();

                // Gửi mã xác nhận qua email
                boolean emailSent = emailService.sendVerificationCode(email, verificationCode, userName);

                if (emailSent) {
                    model.addAttribute("message",
                            "Mã xác nhận đã được gửi đến email " + email + ". Vui lòng kiểm tra hộp thư.");
                    model.addAttribute("messageType", "success");
                    model.addAttribute("showVerificationForm", true);
                    model.addAttribute("email", email);
                } else {
                    model.addAttribute("message", "Có lỗi xảy ra khi gửi email. Vui lòng thử lại.");
                    model.addAttribute("messageType", "error");
                }
            } else {
                model.addAttribute("message", "Email không tồn tại trong hệ thống");
                model.addAttribute("messageType", "error");
            }
        } catch (Exception e) {
            model.addAttribute("message", "Email không tồn tại trong hệ thống");
            model.addAttribute("messageType", "error");
        }
        return "forgot-password";
    }

    @PostMapping("/verify-reset-code")
    public String verifyResetCode(@RequestParam("verificationCode") String verificationCode,
            @RequestParam("email") String email, Model model) {
        try {
            // Tìm account theo email
            Account account = accountService.findByEmail(email);
            if (account != null) {
                // Kiểm tra mã xác nhận (so sánh với resetToken đã lưu)
                if (accountService.validatePasswordResetToken(verificationCode)) {
                    // Mã đúng, chuyển đến trang reset password
                    model.addAttribute("token", verificationCode);
                    return "reset-password";
                } else {
                    // Mã sai hoặc hết hạn
                    model.addAttribute("message", "Mã xác nhận không đúng hoặc đã hết hạn. Vui lòng thử lại.");
                    model.addAttribute("messageType", "error");
                    model.addAttribute("showVerificationForm", true);
                    model.addAttribute("email", email);
                }
            } else {
                model.addAttribute("message", "Email không tồn tại trong hệ thống");
                model.addAttribute("messageType", "error");
            }
        } catch (Exception e) {
            model.addAttribute("message", "Có lỗi xảy ra. Vui lòng thử lại.");
            model.addAttribute("messageType", "error");
            model.addAttribute("showVerificationForm", true);
            model.addAttribute("email", email);
        }
        return "forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam("token") String token, Model model) {
        if (!accountService.validatePasswordResetToken(token)) {
            model.addAttribute("message", "Link đặt lại mật khẩu không hợp lệ hoặc đã hết hạn");
            model.addAttribute("messageType", "error");
            return "forgot-password";
        }
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@RequestParam("token") String token,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model) {
        if (!accountService.validatePasswordResetToken(token)) {
            model.addAttribute("message", "Link đặt lại mật khẩu không hợp lệ hoặc đã hết hạn");
            model.addAttribute("messageType", "error");
            return "forgot-password";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("message", "Mật khẩu xác nhận không khớp");
            model.addAttribute("messageType", "error");
            model.addAttribute("token", token);
            return "reset-password";
        }

        // Validate password strength (same as registration)
        PasswordValidator validator = new PasswordValidator(
                new LengthRule(8, 50),
                new CharacterRule(EnglishCharacterData.UpperCase, 1),
                new CharacterRule(EnglishCharacterData.LowerCase, 1),
                new CharacterRule(EnglishCharacterData.Digit, 1),
                new CharacterRule(EnglishCharacterData.Special, 1),
                new IllegalSequenceRule(EnglishSequenceData.Alphabetical, 3, false),
                new IllegalSequenceRule(EnglishSequenceData.Numerical, 3, false),
                new IllegalSequenceRule(EnglishSequenceData.USQwerty, 3, false),
                new WhitespaceRule());

        RuleResult result = validator.validate(new PasswordData(password));
        if (!result.isValid()) {
            model.addAttribute("message",
                    "Mật khẩu ít nhất 8 ký tự, 1 ký tự hoa, 1 ký tự thường, 1 ký tự số, 1 ký tự đặc biệt, không chứa ký tự liền kề");
            model.addAttribute("messageType", "error");
            model.addAttribute("token", token);
            return "reset-password";
        }

        vn.ptithcm.e22.myauction.entity.Account account = accountService.findByResetToken(token);
        accountService.updatePassword(account, password);

        model.addAttribute("message", "Mật khẩu đã được đặt lại thành công. Bạn có thể đăng nhập ngay bây giờ.");
        model.addAttribute("messageType", "success");
        return "login";
    }

}
