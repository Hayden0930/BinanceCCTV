package com.trade.copy.binance.exception;

/**
 * 네트워크 타임아웃 예외를 처리하는 커스텀 예외 클래스
 */
public class NetworkTimeoutException extends RuntimeException {
    private final long timeoutMs;
    private final String endpoint;

    public NetworkTimeoutException(String message, long timeoutMs, String endpoint) {
        super(message);
        this.timeoutMs = timeoutMs;
        this.endpoint = endpoint;
    }

    public NetworkTimeoutException(String message, long timeoutMs, String endpoint, Throwable cause) {
        super(message, cause);
        this.timeoutMs = timeoutMs;
        this.endpoint = endpoint;
    }

    public long getTimeoutMs() {
        return timeoutMs;
    }

    public String getEndpoint() {
        return endpoint;
    }
} 