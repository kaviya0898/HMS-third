package com.sharesync.user_service_sharesync.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public class NewUserDto {

    public @NotNull(message = "Mail id should not be empty") @Email(message = "Invalid mail format") String getUserMailId() {
        return userMailId;
    }

    public void setUserMailId(@NotNull(message = "Mail id should not be empty") @Email(message = "Invalid mail format") String userMailId) {
        this.userMailId = userMailId;
    }

    @NotNull(message="Mail id should not be empty")
    @Email(message="Invalid mail format")
    private String userMailId;
}
