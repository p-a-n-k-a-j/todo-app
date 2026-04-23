package com.pankaj.todoapp.exception;

public class ResourceNotFoundException extends RuntimeException{
   public ResourceNotFoundException(String message){
        super(message);
    }
}
