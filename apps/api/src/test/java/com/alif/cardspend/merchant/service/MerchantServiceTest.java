package com.alif.cardspend.merchant.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import com.alif.cardspend.common.exception.ConflictException;
import com.alif.cardspend.merchant.dto.CreateMerchantRequest;
import com.alif.cardspend.merchant.dto.MerchantResponse;
import com.alif.cardspend.merchant.entity.MerchantCategory;
import com.alif.cardspend.merchant.mapper.MerchantMapper;
import com.alif.cardspend.merchant.repository.MerchantRepository;

@ExtendWith(MockitoExtension.class)
class MerchantServiceTest {

    @Mock
    private MerchantRepository merchants;

    private MerchantService service() {
        return new MerchantService(merchants, Mappers.getMapper(MerchantMapper.class));
    }

    @Test
    void createSavesTrimmedMerchantWithCategory() {
        when(merchants.existsByGooglePlaceId("place-1")).thenReturn(false);
        when(merchants.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        MerchantResponse response = service().create(request(" place-1 "));

        assertThat(response.googlePlaceId()).isEqualTo("place-1");
        assertThat(response.category()).isEqualTo(MerchantCategory.FOOD);
        assertThat(response.latitude()).isEqualByComparingTo("3.158000").hasScaleOf(6);
    }

    @Test
    void createForAlreadySavedPlaceIsConflict() {
        when(merchants.existsByGooglePlaceId("place-1")).thenReturn(true);

        assertThatThrownBy(() -> service().create(request("place-1")))
                .isInstanceOf(ConflictException.class)
                .hasFieldOrPropertyWithValue("code", "DUPLICATE_MERCHANT");
        verify(merchants, never()).saveAndFlush(any());
    }

    @Test
    void createThatLosesARaceIsStillConflict() {
        // Both requests passed the exists check; the unique index stops the second insert.
        when(merchants.existsByGooglePlaceId("place-1")).thenReturn(false);
        when(merchants.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThatThrownBy(() -> service().create(request("place-1")))
                .isInstanceOf(ConflictException.class)
                .hasFieldOrPropertyWithValue("code", "DUPLICATE_MERCHANT");
    }

    private static CreateMerchantRequest request(String placeId) {
        return new CreateMerchantRequest(placeId, "Kopi Corner", "Jalan Ampang", new BigDecimal("3.158"),
                new BigDecimal("101.712"), "cafe");
    }
}
