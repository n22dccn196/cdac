package vn.ptithcm.e22.myauction.service;

public interface EmailService {
    /**
     * Gửi mã xác nhận đến email người dùng
     * 
     * @param toEmail          Email người nhận
     * @param verificationCode Mã xác nhận 6 số
     * @param username         Tên người dùng
     * @return true nếu gửi thành công, false nếu thất bại
     */
    boolean sendVerificationCode(String toEmail, String verificationCode, String username);

    /**
     * Tạo mã xác nhận 6 số ngẫu nhiên
     * 
     * @return Mã xác nhận 6 số
     */
    String generateVerificationCode();
}