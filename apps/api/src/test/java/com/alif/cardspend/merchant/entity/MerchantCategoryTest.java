package com.alif.cardspend.merchant.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

class MerchantCategoryTest {

    @ParameterizedTest
    @CsvSource({
            "cafe, FOOD",
            "japanese_restaurant, FOOD",
            "gas_station, FUEL",
            "ATM, ATM",
            "convenience_store, RETAIL",
            "museum, OTHER"
    })
    void mapsGooglePlaceTypes(String placeType, MerchantCategory expected) {
        assertThat(MerchantCategory.fromPlaceType(placeType)).isEqualTo(expected);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void missingTypeIsOther(String placeType) {
        assertThat(MerchantCategory.fromPlaceType(placeType)).isEqualTo(MerchantCategory.OTHER);
    }
}
