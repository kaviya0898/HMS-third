package com.sharesync.user_service_sharesync.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class LoginRequestDto {

    @NotNull(message="Mail id should not be empty")
    @Email(message="Invalid mail format")
    private String userMailId;

    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must be at least 8 characters long and include an uppercase letter, a lowercase letter, a number, and a special character."
    )
    private String password;

    public @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must be at least 8 characters long and include an uppercase letter, a lowercase letter, a number, and a special character."
    ) String getPassword() {
        return password;
    }

    public void setPassword(@Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must be at least 8 characters long and include an uppercase letter, a lowercase letter, a number, and a special character."
    ) String password) {
        this.password = password;
    }

    public @NotNull(message = "Mail id should not be empty") @Email(message = "Invalid mail format") String getUserMailId() {
        return userMailId;
    }

    public void setUserMailId(@NotNull(message = "Mail id should not be empty") @Email(message = "Invalid mail format") String userMailId) {
        this.userMailId = userMailId;
    }
}
