package com.trade.copy.binance.exception;

/**
 * Binance API 호출 중 발생하는 예외를 처리하는 커스텀 예외 클래스
 */
public class BinanceApiException extends RuntimeException {
    private final int statusCode;
    private final String errorCode;
    private final String endpoint;

    public BinanceApiException(String message, int statusCode, String errorCode, String endpoint) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
        this.endpoint = endpoint;
    }

    public BinanceApiException(String message, int statusCode, String endpoint) {
        this(message, statusCode, null, endpoint);
    }

    public BinanceApiException(String message, String endpoint) {
        this(message, 0, null, endpoint);
    }

    public BinanceApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
        this.errorCode = null;
        this.endpoint = null;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getEndpoint() {
        return endpoint;
    }
} 