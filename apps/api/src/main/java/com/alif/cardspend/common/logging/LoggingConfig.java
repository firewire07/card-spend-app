package com.alif.cardspend.common.logging;

import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoggingConfig {

    // Applied to every RestClient.Builder Spring creates, so any future client is logged too.
    @Bean
    RestClientCustomizer outboundLoggingCustomizer() {
        return builder -> builder.requestInterceptor(new OutboundLoggingInterceptor());
    }
}
