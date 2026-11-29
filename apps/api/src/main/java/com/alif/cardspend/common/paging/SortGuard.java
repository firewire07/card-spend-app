package com.alif.cardspend.common.paging;

import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.alif.cardspend.common.exception.BadRequestException;

public final class SortGuard {

    private SortGuard() {
    }

    public static Pageable requireAllowed(Pageable pageable, Set<String> allowedFields) {
        for (Sort.Order order : pageable.getSort()) {
            if (!allowedFields.contains(order.getProperty())) {
                throw new BadRequestException("INVALID_SORT",
                "Cannot sort by '" + order.getProperty() + "'. Allowed: " + allowedFields);
            }
        }

        return pageable;
    }

}
