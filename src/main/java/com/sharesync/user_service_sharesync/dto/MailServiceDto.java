package com.sharesync.user_service_sharesync.dto;

public class MailServiceDto {

    private String userMailId;
    private String otp;

    public MailServiceDto(String userMailId, String otp) {
        this.userMailId=userMailId;
        this.otp=otp;
    }

    public String getUserMailId() {
        return userMailId;
    }

    public void setUserMailId(String userMailId) {
        this.userMailId = userMailId;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }


}
