package com.anshulp.zeta.expensetracker.error;

import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
public class ApiError {

    private LocalDateTime timeStamp;
    private String error;
    private HttpStatus statusCode;

   public ApiError(String error, HttpStatus statusCode) {
        timeStamp = LocalDateTime.now();
        this.error = error;
        this.statusCode = statusCode;
    }
}