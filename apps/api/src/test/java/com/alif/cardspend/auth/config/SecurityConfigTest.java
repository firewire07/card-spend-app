package com.alif.cardspend.auth.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alif.cardspend.common.security.ApiAuthenticationEntryPoint;

@WebMvcTest(SecurityConfigTest.ProtectedController.class)
@Import({ SecurityConfig.class, ApiAuthenticationEntryPoint.class, SecurityConfigTest.ProtectedController.class,
        SecurityConfigTest.RejectingDecoder.class })
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void requestWithoutTokenIs401InTheApiErrorShape() throws Exception {
        mockMvc.perform(get("/api/v1/protected"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.path").value("/api/v1/protected"));
    }

    @Test
    void invalidTokenIs401() throws Exception {
        mockMvc.perform(get("/api/v1/protected").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void validTokenReachesTheController() throws Exception {
        mockMvc.perform(get("/api/v1/protected").with(jwt()))
                .andExpect(status().isOk());
    }

    @RestController
    static class ProtectedController {

        @GetMapping("/api/v1/protected")
        String protectedEndpoint() {
            return "ok";
        }
    }

    static class RejectingDecoder {

        @Bean
        JwtDecoder jwtDecoder() {
            return token -> {
                throw new BadJwtException("Malformed token");
            };
        }
    }
}
