package com.warkop.exception;

import com.warkop.model.Status;
import com.warkop.service.ServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<Status> handleServiceException(ServiceException ex) {
        Status status = new Status();
        status.setResponseCode(HttpStatus.BAD_REQUEST.value());
        status.setResponseMessage(ex.getMessage());
        return new ResponseEntity<>(status, HttpStatus.BAD_REQUEST);
    }
}
