package com.sharesync.user_service_sharesync.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class OtpDto
{
    @NotNull(message="Identifier should not be null")
    private String uuid;

    @NotNull(message="OTP should not be null")
    @Size(max=6,message="OTP must be 6 characters")
    private String otp;

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public @NotNull(message = "Identifier should not be null") String getUuid() {
        return uuid;
    }

    public void setUuid(@NotNull(message = "Identifier should not be null") String uuid) {
        this.uuid = uuid;
    }
}
