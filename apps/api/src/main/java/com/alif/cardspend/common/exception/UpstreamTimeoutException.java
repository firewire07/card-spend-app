package com.alif.cardspend.common.exception;

public class UpstreamTimeoutException extends RuntimeException {

    public UpstreamTimeoutException(String upstream, Throwable cause) {
        super(upstream + " did not respond in time", cause);
    }
}
