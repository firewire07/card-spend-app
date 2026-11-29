package com.alif.cardspend.demo;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.alif.cardspend.cardtransaction.entity.CardTransaction;
import com.alif.cardspend.cardtransaction.repository.CardTransactionRepository;
import com.alif.cardspend.merchant.entity.Merchant;
import com.alif.cardspend.merchant.entity.MerchantCategory;
import com.alif.cardspend.merchant.repository.MerchantRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoDataSeeder implements ApplicationRunner {

    private static final String MARKER_PLACE_ID = "demo-place-coffee";

    private final MerchantRepository merchants;
    private final CardTransactionRepository transactions;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (merchants.existsByGooglePlaceId(MARKER_PLACE_ID)) {
            log.info("Demo data already present, skipping");
            return;
        }

        Merchant coffee = merchant(MARKER_PLACE_ID, "Bangsar Coffee House", "Jalan Telawi, Bangsar",
                "3.131620", "101.671020", MerchantCategory.FOOD);
        Merchant fuel = merchant("demo-place-fuel", "Jalan Duta Fuel Stop", "Jalan Duta, Kuala Lumpur",
                "3.171440", "101.672120", MerchantCategory.FUEL);
        Merchant atm = merchant("demo-place-atm", "Mid Valley ATM Lobby", "Mid Valley City, Kuala Lumpur",
                "3.117980", "101.677410", MerchantCategory.ATM);
        Merchant books = merchant("demo-place-books", "Pavilion Book Corner", "Jalan Bukit Bintang",
                "3.149010", "101.713400", MerchantCategory.RETAIL);

        List<CardTransaction> seeded = List.of(
                spend(coffee, 1, "4821", "18.50", "MYR", "2026-11-02T01:15:00Z"),
                spend(coffee, 2, "4821", "4.20", "USD", "2026-11-03T02:40:00Z"),
                spend(fuel, 3, "7310", "95.00", "MYR", "2026-11-03T10:05:00Z"),
                spend(books, 4, "7310", "42.00", "SGD", "2026-11-04T06:30:00Z"),
                spend(atm, 5, "1945", "300.00", "MYR", "2026-11-05T13:00:00Z"),
                spend(coffee, 6, "1945", "120.00", "THB", "2026-11-06T03:20:00Z"),
                spend(books, 7, "4821", "35.90", "EUR", "2026-11-07T08:45:00Z"),
                spend(fuel, 8, "4821", "60.00", "MYR", "2026-11-09T00:30:00Z"),
                spend(coffee, 9, "7310", "2500", "JPY", "2026-11-10T04:10:00Z"),
                spend(atm, 10, "7310", "200.00", "MYR", "2026-11-12T11:25:00Z"),
                spend(books, 11, "1945", "15.75", "GBP", "2026-11-14T07:55:00Z"),
                spend(fuel, 12, "1945", "80.00", "MYR", "2026-11-16T09:15:00Z"),
                spend(coffee, 13, "4821", "22.00", "MYR", "2026-11-18T01:50:00Z"));
        seeded.get(2).reverse();
        seeded.get(6).reverse();
        transactions.saveAll(seeded);

        log.info("Seeded {} demo merchants and {} card transactions", 4, seeded.size());
    }

    private Merchant merchant(String placeId, String name, String address, String lat, String lng,
            MerchantCategory category) {
        return merchants.save(new Merchant(placeId, name, address, new BigDecimal(lat), new BigDecimal(lng), category));
    }

    private static CardTransaction spend(Merchant merchant, int n, String cardLast4, String amount, String currency,
            String transactedAt) {
        return new CardTransaction(merchant, "demo-" + n, cardLast4, new BigDecimal(amount), currency,
                Instant.parse(transactedAt));
    }
}
