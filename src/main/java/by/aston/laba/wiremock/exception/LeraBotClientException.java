package by.aston.laba.wiremock.exception;

import lombok.Getter;

@Getter
public class LeraBotClientException extends RuntimeException {
    private final String code;

    public LeraBotClientException(String message, String code) {
        super(message);
        this.code = code;
    }

    public LeraBotClientException(String message, String code, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}
