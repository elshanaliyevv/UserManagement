package com.elshan.usermanagement.exception;

import lombok.Data;


public class InvalidPaswwordException extends RuntimeException{

    public InvalidPaswwordException (String message){super(message);}
}
