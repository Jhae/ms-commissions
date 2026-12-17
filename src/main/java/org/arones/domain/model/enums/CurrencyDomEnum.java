package org.arones.domain.model.enums;

import lombok.Getter;

@Getter
public enum CurrencyDomEnum {
    PEN("Soles"), USD("Dolares");
    private final String name;

    CurrencyDomEnum(String name) {
        this.name = name;
    }
}
