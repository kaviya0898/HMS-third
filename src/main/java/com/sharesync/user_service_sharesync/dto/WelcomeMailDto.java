package com.sharesync.user_service_sharesync.dto;

public class WelcomeMailDto {

    public WelcomeMailDto(String mailId) {
        this.userMailId=mailId;
    }

    public String getUserMailId() {
        return userMailId;
    }

    public void setUserMailId(String userMailId) {
        this.userMailId = userMailId;
    }

    private String userMailId;
}
