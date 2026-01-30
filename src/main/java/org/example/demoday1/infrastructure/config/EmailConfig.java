package org.example.demoday1.infrastructure.config;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class EmailConfig {


    private final JavaMailSender mailSender;

    public String generateOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000); // đảm bảo 6 số
        return String.valueOf(otp);
    }

    public String sendOtpEmail(String toEmail) {
        String otp = generateOtp();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("quantu212004@gmail.com");
        message.setTo(toEmail);
        message.setSubject("Mã OTP xác thực đăng nhập");
        message.setText("Mã OTP của bạn là: " + otp + "\nOTP có hiệu lực trong 5 phút.");

        mailSender.send(message);
        System.out.println("OTP sent successfully: " + otp);

        return otp; // TRẢ OTP RA ĐỂ LOGIN LƯU
    }
}
