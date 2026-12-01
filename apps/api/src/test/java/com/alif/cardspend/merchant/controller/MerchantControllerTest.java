package com.alif.cardspend.merchant.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.alif.cardspend.common.exception.ConflictException;
import com.alif.cardspend.merchant.service.MerchantService;
import com.alif.cardspend.support.SignedInWebMvc;

@WebMvcTest(MerchantController.class)
@Import(SignedInWebMvc.class)
class MerchantControllerTest {

    private static final String VALID_BODY = """
            {"googlePlaceId":"place-1","name":"Kopi Corner","latitude":3.158,"longitude":101.712,"placeType":"cafe"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MerchantService merchantService;

    @Test
    void duplicatePlaceIs409() throws Exception {
        when(merchantService.create(any()))
                .thenThrow(new ConflictException("DUPLICATE_MERCHANT", "Merchant already saved for place place-1"));

        mockMvc.perform(post("/api/v1/merchants").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_MERCHANT"));
    }

    @Test
    void latitudeOutOfRangeIs400() throws Exception {
        String body = VALID_BODY.replace("3.158", "95.0");

        mockMvc.perform(post("/api/v1/merchants").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field").value("latitude"));
        verifyNoInteractions(merchantService);
    }

    @Test
    void malformedJsonIs400() throws Exception {
        mockMvc.perform(post("/api/v1/merchants").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }
}
