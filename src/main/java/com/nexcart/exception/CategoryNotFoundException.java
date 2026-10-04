package com.nexcart.exception;

public class CategoryNotFoundException extends RuntimeException{

    //constructor
    public CategoryNotFoundException(String message) {
        super(message);
    }
}
