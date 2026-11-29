package com.alif.cardspend.common.exception;

public class InvalidStateException extends ConflictException {

    public InvalidStateException(String message) {
        super("INVALID_STATE", message);
    }

}
