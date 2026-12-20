package com.warkop.model;

import org.springframework.http.HttpStatus;

public class ApiResponse<T> {
    private Status status;
    private T data;

    public ApiResponse() {
    }

    public ApiResponse(Status status, T data) {
        this.status = status;
        this.data = data;
    }

    public static <T> ApiResponse<T> ok(T data) {
        return of(HttpStatus.OK, "Success", data);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return of(HttpStatus.OK, message, data);
    }

    public static <T> ApiResponse<T> created(T data) {
        return of(HttpStatus.CREATED, "Created", data);
    }

    public static ApiResponse<Void> message(HttpStatus httpStatus, String message) {
        return of(httpStatus, message, null);
    }

    private static <T> ApiResponse<T> of(HttpStatus httpStatus, String message, T data) {
        Status s = new Status();
        s.setResponseCode(httpStatus.value());
        s.setResponseMessage(message);
        return new ApiResponse<>(s, data);
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
