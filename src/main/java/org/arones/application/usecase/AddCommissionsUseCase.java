package org.arones.application.usecase;

import static org.arones.domain.model.DomainConstants.BG_ONE_THOUSAND;

import java.math.BigDecimal;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import org.arones.application.port.out.AddedComissionsEventPort;
import org.arones.domain.exception.NotAllowedCurrencyException;
import org.arones.domain.model.ComissionDom;
import org.arones.domain.model.TransferDom;
import org.arones.domain.model.enums.CurrencyDomEnum;
import org.arones.domain.model.enums.TransfTypeDomEnum;

@ApplicationScoped
@Slf4j
public class AddCommissionsUseCase {

    private final AddedComissionsEventPort addedComissionsEventPort;

    public AddCommissionsUseCase(AddedComissionsEventPort addedComissionsEventPort) {
        this.addedComissionsEventPort = addedComissionsEventPort;
    }

    public void execute(TransferDom transferDom) {
        log.info("Inicia caso de uso - transferDom: {}", transferDom);

        final CurrencyDomEnum originCurr = transferDom.originAccCurrency();
        final CurrencyDomEnum requestedCurrency = transferDom.requestedCurrency();
        final CurrencyDomEnum destinyCurr = transferDom.destinyAccCurrency();

        if (requestedCurrency != destinyCurr) {
            throw new NotAllowedCurrencyException(
                    "Moneda de cuenta destino [%s] y de transferencia [%s] no compatibles"
                    .formatted(requestedCurrency.toString(),
                                destinyCurr.toString())
            );
        }

        // Comision Tranferencia a otros bancos
        if (transferDom.type() == TransfTypeDomEnum.INTERBANCARIA) {
            log.debug("transferencia es Interbancaria");
            log.debug("se aplicara comision de Tranferencia a otros bancos");

            final BigDecimal comissionAmount = switch (originCurr) {
                case PEN -> new BigDecimal("0.50");
                case USD -> new BigDecimal("1.00");
            };
            final ComissionDom otherBankComisssion = ComissionDom.builder()
                    .code(ComissionDom.OTHER_BANK_CODE)
                    .reason("Transferencia a otros bancos")
                    .amount(comissionAmount)
                    .build();

            transferDom.commissions().add(otherBankComisssion);
            log.debug("comision agregada - otherBankComisssion: {}", otherBankComisssion);
        }

        // Comision ITF
        if (transferDom.amount().compareTo(BG_ONE_THOUSAND) == 1) {
            log.debug("monto [{}] supera los 1000.00", transferDom.amount());
            log.debug("se aplicara comission: Impuesto a Transferencias Financieras(ITF)");

            final BigDecimal comissionAmount = switch (originCurr) {
                case PEN -> new BigDecimal("0.50");
                case USD -> new BigDecimal("1.00");
            };
            final ComissionDom itfComission = ComissionDom.builder()
                    .code(ComissionDom.ITF_CODE)
                    .reason("Impuesto a Transferencias Financieras(ITF)")
                    .amount(comissionAmount)
                    .build();

            transferDom.commissions().add(itfComission);
            log.debug("comision agregada - itfComission: {}", itfComission);
        }

        // Comision Conversion Moneda
        if (originCurr != requestedCurrency) {
            log.debug("monto a transferir requiere conversion de [{}] a [{}]",
                    originCurr, requestedCurrency);
            log.debug("Se aplicara comission: Conversion de moneda");

            final BigDecimal comissionAmount = switch (originCurr) {
                case PEN -> new BigDecimal("5.00");
                case USD -> new BigDecimal("2.00");
            };

            final ComissionDom conversionComission = ComissionDom.builder()
                    .code(ComissionDom.CONVERSION_CODE)
                    .reason("Conversion de moneda %s a %s"
                            .formatted(originCurr.getName(), requestedCurrency.getName()))
                    .amount(comissionAmount)
                    .build();

            transferDom.commissions().add(conversionComission);
            log.debug("comision agregada - conversionComission: {}", conversionComission);
        }
        log.info("se publicara evento con las comisiones agregadas");

        addedComissionsEventPort.sendAddedComssionsEvent(transferDom);

    }

    public void compensate(TransferDom transferDom) {
        log.info("COMPENSANDOOOOOO");
    }

}
