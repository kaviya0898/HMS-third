package com.sharesync.user_service_sharesync.apiResponse;

import org.springframework.http.HttpStatus;

public class ApiResponse <T>{

    private String message;
    private T data;
    private int statusCode;

    public ApiResponse(HttpStatus httpStatus, String message, T data) {
        this.message=message;
        this.data=data;
        this.statusCode= httpStatus.value();
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
