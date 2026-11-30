package com.alif.cardspend.common.paging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.alif.cardspend.common.exception.BadRequestException;

class SortGuardTest {

    private static final Set<String> ALLOWED = Set.of("transactedAt", "amount");

    @Test
    void allowedSortPassesThrough() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("amount"));

        assertThat(SortGuard.requireAllowed(pageable, ALLOWED)).isSameAs(pageable);
    }

    @Test
    void unknownSortFieldIsRejected() {
        // Without the guard, any entity field (or a typo) would reach the query.
        Pageable pageable = PageRequest.of(0, 10, Sort.by("cardLast4"));

        assertThatThrownBy(() -> SortGuard.requireAllowed(pageable, ALLOWED))
                .isInstanceOf(BadRequestException.class)
                .hasFieldOrPropertyWithValue("code", "INVALID_SORT");
    }
}
