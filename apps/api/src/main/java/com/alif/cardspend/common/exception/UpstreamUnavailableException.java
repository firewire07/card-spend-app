package com.alif.cardspend.common.exception;

public class UpstreamUnavailableException extends RuntimeException {

    public UpstreamUnavailableException(String upstream, Throwable cause) {
        super(upstream + " is unavailable", cause);
    }
}
