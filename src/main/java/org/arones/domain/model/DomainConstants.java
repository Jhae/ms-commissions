package org.arones.domain.model;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class DomainConstants {
    public static final Pattern NAMES_PATTERN = Pattern.compile("^[a-zA-Z ]+$");
    public static final Pattern ACCOUNTS_PATTERN = Pattern.compile("^[0-9]{7,}$");
    public static final Pattern MESSAGES_PATTERN = Pattern.compile("^[a-zA-Z0-9 ]*$");

    public static final BigDecimal SOLES_TO_DOLARS = new BigDecimal("3.6");
    public static final BigDecimal DOLARS_TO_SOLES = new BigDecimal("3.4");
    public static final BigDecimal BG_ONE_THOUSAND = new BigDecimal(1000);


}
