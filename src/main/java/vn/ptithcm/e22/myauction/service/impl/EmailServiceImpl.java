package vn.ptithcm.e22.myauction.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import vn.ptithcm.e22.myauction.service.EmailService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.security.SecureRandom;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    private static final SecureRandom random = new SecureRandom();

    @Override
    public boolean sendVerificationCode(String toEmail, String verificationCode, String username) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, "Đấu Giá Trực Tuyến");
            helper.setTo(toEmail);
            helper.setSubject("🔐 Mã Xác Nhận Đặt Lại Mật Khẩu - Đấu Giá Trực Tuyến");

            String htmlContent = buildEmailContent(verificationCode, username);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public String generateVerificationCode() {
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    private String buildEmailContent(String verificationCode, String username) {
        return "<!DOCTYPE html>" +
                "<html lang='vi'>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "<title>Mã Xác Nhận</title>" +
                "</head>" +
                "<body style='font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px;'>"
                +
                "<div style='background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 30px; text-align: center; border-radius: 10px 10px 0 0;'>"
                +
                "<h1 style='color: white; margin: 0; font-size: 28px;'>🔐 Đặt Lại Mật Khẩu</h1>" +
                "</div>" +
                "<div style='background: #f8f9fa; padding: 30px; border-radius: 0 0 10px 10px; border: 1px solid #e9ecef;'>"
                +
                "<p style='font-size: 16px; margin-bottom: 20px;'>Xin chào <strong>" + username + "</strong>,</p>" +
                "<p style='font-size: 16px; margin-bottom: 20px;'>Bạn đã yêu cầu đặt lại mật khẩu cho tài khoản tại <strong>Đấu Giá Trực Tuyến</strong>.</p>"
                +
                "<p style='font-size: 16px; margin-bottom: 30px;'>Vui lòng sử dụng mã xác nhận sau đây:</p>" +
                "<div style='background: #fff; border: 2px solid #667eea; border-radius: 8px; padding: 20px; text-align: center; margin: 20px 0;'>"
                +
                "<h2 style='color: #667eea; font-size: 32px; margin: 0; letter-spacing: 4px; font-weight: bold;'>"
                + verificationCode + "</h2>" +
                "</div>" +
                "<div style='background: #fff3cd; border: 1px solid #ffeaa7; border-radius: 5px; padding: 15px; margin: 20px 0;'>"
                +
                "<p style='margin: 0; font-size: 14px; color: #856404;'>" +
                "<strong>⚠️ Lưu ý quan trọng:</strong><br>" +
                "• Mã này có hiệu lực trong <strong>15 phút</strong><br>" +
                "• Không chia sẻ mã này với bất kỳ ai<br>" +
                "• Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này" +
                "</p>" +
                "</div>" +
                "<p style='font-size: 14px; color: #6c757d; text-align: center; margin-top: 30px;'>" +
                "Email này được gửi tự động từ hệ thống <strong>Đấu Giá Trực Tuyến</strong><br>" +
                "Vui lòng không trả lời email này." +
                "</p>" +
                "</div>" +
                "<div style='background: #6c757d; color: white; text-align: center; padding: 15px; border-radius: 0 0 10px 10px; font-size: 12px;'>"
                +
                "<p style='margin: 0;'>© 2024 Đấu Giá Trực Tuyến. Tất cả quyền được bảo lưu.</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
}