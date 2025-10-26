package by.aston.laba.wiremock.config.props;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("integration.bank")
public record BankIntegrationProperties (
    String host,
    String url,
    Timeout timeout
) {

    public record Timeout (
        int readTimeout,
        int connectTimeout
    ) {}
}

