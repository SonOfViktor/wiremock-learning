package by.aston.laba.wiremock.config;

import by.aston.laba.wiremock.config.props.BankIntegrationProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class ClientConfig {
    private final BankIntegrationProperties integrationProperties;

    @Bean
    public RestClient bankRestClient(RestClient.Builder builder) {
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setConnectTimeout(integrationProperties.timeout().connectTimeout());
        factory.setReadTimeout(integrationProperties.timeout().readTimeout());

        return builder
                .baseUrl(integrationProperties.host())
                .requestFactory(factory)
                .build();
    }
}
