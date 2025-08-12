package com.example.tshirts.exception;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}