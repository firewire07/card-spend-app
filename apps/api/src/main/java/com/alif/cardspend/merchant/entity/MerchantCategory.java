package com.alif.cardspend.merchant.entity;

import java.util.Locale;
import java.util.Set;

public enum MerchantCategory {
    FOOD,
    FUEL,
    ATM,
    RETAIL,
    OTHER;

    private static final Set<String> FOOD_TYPES = Set.of(
        "restaurant",
        "cafe",
        "coffee_shop",
        "bakery",
        "bar",
        "meal_takeaway",
        "meal_delivery",
        "food_court");

    private static final Set<String> FUEL_TYPES = Set.of(
        "gas_station",
        "electric_vehicle_charging_station"
    );

    private static final Set<String> ATM_TYPES = Set.of(
        "atm",
        "bank"
    );

    private static final Set<String> RETAIL_TYPES = Set.of(
        "shopping_mall",
        "supermarket",
        "pharmacy",
        "drugstore"
    );

    public static MerchantCategory fromPlaceType(String placeType) {
        if (placeType == null || placeType.isBlank()) {
            return OTHER;
        }
        String type = placeType.trim().toLowerCase(Locale.ROOT);
        if (FOOD_TYPES.contains(type) || type.endsWith("_restaurant")) {
            return FOOD;
        }
        if (FUEL_TYPES.contains(type)) {
            return FUEL;
        }
        if (ATM_TYPES.contains(type)) {
            return ATM;
        }
        if (RETAIL_TYPES.contains(type) || type.endsWith("_store")) {
            return RETAIL;
        }
        return OTHER;
    }
}