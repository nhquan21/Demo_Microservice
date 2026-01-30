package org.example.demoday1.user.application.dto;

public class OtpInfo {
    private String otp;
    private long createdAt;

    public OtpInfo(String otp) {
        this.otp = otp;
        this.createdAt = System.currentTimeMillis();
    }

    public String getOtp() {
        return otp;
    }

    public boolean isExpired() {
        // Hết hạn sau 1 phút
        return System.currentTimeMillis() - createdAt > 1 * 60 * 1000;
    }
}

