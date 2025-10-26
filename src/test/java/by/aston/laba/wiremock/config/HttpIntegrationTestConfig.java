package by.aston.laba.wiremock.config;

import com.github.tomakehurst.wiremock.extension.responsetemplating.ResponseTemplateTransformer;
import org.springframework.cloud.contract.wiremock.WireMockConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HttpIntegrationTestConfig {

    @Bean
    WireMockConfigurationCustomizer wiremockCustomizer() {
        ResponseTemplateTransformer globalTemplateTransformer = ResponseTemplateTransformer.builder().global(true).build();
        return config -> config.extensions(globalTemplateTransformer);
    }
}
