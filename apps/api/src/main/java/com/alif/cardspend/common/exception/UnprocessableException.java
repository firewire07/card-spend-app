package com.alif.cardspend.common.exception;

import lombok.Getter;

@Getter
public class UnprocessableException extends RuntimeException {

    private final String code;

    public UnprocessableException(String code, String message) {
        super(message);
        this.code = code;
    }
}
