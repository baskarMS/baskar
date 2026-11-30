package com.baskar.currency.service;

public class RateNotFoundException extends RuntimeException {
    public RateNotFoundException(String message) { super(message); }
}
