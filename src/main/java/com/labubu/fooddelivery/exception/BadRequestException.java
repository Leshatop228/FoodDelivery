package com.labubu.fooddelivery.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends ApiRequestException {

    public BadRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
