package org.arones.domain.model;

import static org.arones.domain.model.DomainConstants.ACCOUNTS_PATTERN;
import static org.arones.domain.model.DomainConstants.MESSAGES_PATTERN;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import lombok.Builder;
import org.apache.commons.lang3.StringUtils;
import org.arones.domain.model.enums.CurrencyDomEnum;
import org.arones.domain.model.enums.TransfTypeDomEnum;
import org.arones.domain.model.enums.TransferStatusEnumDom;

@Builder(toBuilder = true)
public record TransferDom(
        UUID                  trx,
        TransferStatusEnumDom status,
        Long                  cliId,
        String                originAccNumber,
        CurrencyDomEnum       originAccCurrency,
        String                cliFullName,
        BigDecimal            amount,
        CurrencyDomEnum       requestedCurrency,
        String                destinyAccount,
        CurrencyDomEnum       destinyAccCurrency,
        String                destinyFullName,
        TransfTypeDomEnum     type,
        List<ComissionDom>    commissions,
        BigDecimal            totalDebited,
        String                message,
        OffsetDateTime        createdAt
) {
    public TransferDom {
        // trx
        Objects.requireNonNull(trx, "Trx no puede ser nulo");
        // status
        Objects.requireNonNull(status, "Status no puede ser nulo");
        // originAccNumber
        if (StringUtils.isBlank(originAccNumber)) {
            throw new IllegalArgumentException(
                    "Cuenta origen no puede ser nulo o vacio");
        }
        if (!ACCOUNTS_PATTERN.matcher(originAccNumber).matches()) {
            throw new IllegalArgumentException(
                    "Cuenta origen debe tener 7 o mas digitos");
        }
        // cliId
        Objects.requireNonNull(cliId, "El Id de cliente no puede ser nulo");
        if (cliId < 0) {
            throw new IllegalArgumentException(
                    "El Id de cliente debe ser positivo");
        }
        // cliFullName
        if (StringUtils.isBlank(cliFullName)) {
            throw new IllegalArgumentException(
                    "Nombre de cliente no puede ser nulo o vacio");
        }
        if (!DomainConstants.NAMES_PATTERN.matcher(cliFullName).matches()) {
            throw new IllegalArgumentException(
                    "Nombre de cliente debe tener solo letras, numeros y espacios");
        }
        // originAccCurrency - null
        // amount
        Objects.requireNonNull(amount, "Monto no puede ser nulo");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Monto debe ser mayor a 0.00");
        }
        // requestedCurrency
        Objects.requireNonNull(requestedCurrency, "Moneda Solicitada no puede ser nulo");
        // destinyAccount
        if (StringUtils.isBlank(destinyAccount)) {
            throw new IllegalArgumentException(
                    "Cuenta destino no puede ser nulo o vacio");
        }
        if (!ACCOUNTS_PATTERN.matcher(destinyAccount).matches()) {
            throw new IllegalArgumentException(
                    "Cuenta destino debe tener 7 o mas digitos");
        }
        // destinyAccCurrency - null
//        Objects.requireNonNull(destinyAccCurrency, "destinyAccCurrency no puede ser nulo");
        // destinyFullName - null
        if (StringUtils.isNotBlank(destinyFullName)
                && !DomainConstants.NAMES_PATTERN.matcher(destinyFullName).matches()) {
            throw new IllegalArgumentException(
                    "Nombre de cliente debe tener solo letras, numeros y espacios");
        }
        // type
        Objects.requireNonNull(type, "Tipo no puede ser nulo");
        // commissions - null
        commissions = Objects.requireNonNullElse(commissions, new ArrayList<>());
        // message - null
        if ( Objects.nonNull(message)
                && !MESSAGES_PATTERN.matcher(message).matches()) {
            throw new IllegalArgumentException(
                    "Mensaje solo debe tener letras numeros y espacios");
        }
        // totalDebited - null
        if ( Objects.nonNull(totalDebited) && totalDebited.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Total debitado no puede ser menor a 0.00");
        }
        // createdAt
        Objects.requireNonNull(createdAt, "CreatedAt no piuede ser nulo");

        /* Reglas */
        /* Cta origen y destino */
        if (originAccNumber.equals(destinyAccount)) {
            throw new IllegalArgumentException(
                    "La cuenta origen y destino no pueden ser iguales");
        }
    }
}
