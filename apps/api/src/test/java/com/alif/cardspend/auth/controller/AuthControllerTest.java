package com.alif.cardspend.auth.controller;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.alif.cardspend.auth.config.SecurityConfig;
import com.alif.cardspend.auth.dto.AuthResponse;
import com.alif.cardspend.auth.dto.AuthResult;
import com.alif.cardspend.auth.service.AuthService;
import com.alif.cardspend.auth.web.RefreshCookieFactory;
import com.alif.cardspend.common.exception.UnauthorizedException;
import com.alif.cardspend.common.security.ApiAuthenticationEntryPoint;
import com.alif.cardspend.support.TestData;
import com.alif.cardspend.user.dto.UserResponse;

import jakarta.servlet.http.Cookie;

@WebMvcTest(AuthController.class)
@Import({ SecurityConfig.class, ApiAuthenticationEntryPoint.class, RefreshCookieFactory.class })
class AuthControllerTest {

    private static final String LOGIN_BODY = """
            {"email":"demo@example.com","password":"correct horse"}
            """;
    private static final AuthResult SIGNED_IN = new AuthResult(
            new AuthResponse("access-token", 900, new UserResponse(TestData.USER_ID, "demo@example.com")),
            "new-refresh-token");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void loginReturnsAccessTokenAndSetsRefreshCookie() throws Exception {
        when(authService.login(any())).thenReturn(SIGNED_IN);

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.user.email").value("demo@example.com"))
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, allOf(
                        containsString("refresh_token=new-refresh-token"),
                        containsString("Path=/api/v1/auth"),
                        containsString("HttpOnly"),
                        containsString("SameSite=Strict"))));
    }

    @Test
    void wrongPasswordIs401() throws Exception {
        when(authService.login(any()))
                .thenThrow(new UnauthorizedException("INVALID_CREDENTIALS", "Email or password is incorrect"));

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(LOGIN_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
    }

    @Test
    void invalidEmailIs400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(LOGIN_BODY.replace("demo@example.com", "not-an-email")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field").value("email"));
        verifyNoInteractions(authService);
    }

    @Test
    void refreshRotatesTheCookie() throws Exception {
        when(authService.refresh("old-refresh-token")).thenReturn(SIGNED_IN);

        mockMvc.perform(post("/api/v1/auth/refresh").cookie(new Cookie("refresh_token", "old-refresh-token")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("refresh_token=new-refresh-token")));
    }

    @Test
    void refreshWithoutCookieIs401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/refresh"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_REFRESH_TOKEN"));
        verifyNoInteractions(authService);
    }

    @Test
    void logoutRevokesTheTokenAndClearsTheCookie() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout").cookie(new Cookie("refresh_token", "old-refresh-token")))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, allOf(
                        containsString("refresh_token="),
                        containsString("Max-Age=0"))));
        verify(authService).logout("old-refresh-token");
    }
}
