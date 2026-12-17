package org.arones.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

import lombok.Builder;
import org.apache.commons.lang3.StringUtils;

@Builder
public record ComissionDom(
        String code,
        String reason,
        BigDecimal amount
) {
    public static String ITF_CODE = "BCM-ITF";
    public static String CONVERSION_CODE = "BCM-CNV";
    public static String OTHER_BANK_CODE = "BCM-OBK";
    public ComissionDom {
        // id
        Objects.requireNonNull(code, "code no puede ser nulo");
        // reason
        if (StringUtils.isBlank(reason)) {
            throw new IllegalArgumentException("reason no puede ser vavio o nulo");
        }
        // amount
        Objects.requireNonNull(amount, "Id no puede ser nulo");
    }
}
