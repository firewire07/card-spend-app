package com.alif.cardspend.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import com.alif.cardspend.auth.config.SecurityConfig;
import com.alif.cardspend.common.security.ApiAuthenticationEntryPoint;

@TestConfiguration
@Import({ SecurityConfig.class, ApiAuthenticationEntryPoint.class })
public class SignedInWebMvc {

    @Bean
    JwtDecoder jwtDecoder() {
        return token -> {
            throw new BadJwtException("Tests sign requests with jwt(), not real tokens");
        };
    }

    @Bean
    MockMvcBuilderCustomizer signedInByDefault() {
        return builder -> builder.defaultRequest(get("/").with(jwt().jwt(token -> token.subject(TestData.USER_ID.toString()))));
    }
}
