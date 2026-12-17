package org.arones.infrastructure.adapter.in;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.arones.application.usecase.AddCommissionsUseCase;
import org.arones.domain.exception.TransferTypeNotSupportedException;
import org.arones.domain.model.TransferDom;
import org.arones.infrastructure.adapter.TransferEventMapper;
import org.arones.infrastructure.adapter.out.KafkaAddedCommissionsEventAdapter;
import org.arones.transfers.events.TransferEvent;
import org.eclipse.microprofile.reactive.messaging.Incoming;

@ApplicationScoped
@Slf4j
public class KafkaAddCommissionsCmdAdapter {

    private final AddCommissionsUseCase addCommissionsUseCase;
    private final TransferEventMapper transferEventMapper;
    private final KafkaAddedCommissionsEventAdapter kafkaAddedCommissionsEventAdapter;

    @Inject
    public KafkaAddCommissionsCmdAdapter(
            AddCommissionsUseCase addCommissionsUseCase,
            TransferEventMapper transferEventMapper,
            KafkaAddedCommissionsEventAdapter kafkaAddedComissionsEventAdapter
    ) {
        this.addCommissionsUseCase = addCommissionsUseCase;
        this.transferEventMapper = transferEventMapper;
        this.kafkaAddedCommissionsEventAdapter = kafkaAddedComissionsEventAdapter;
    }

    @Incoming("add-commissions-cmd-in")
    public void handleAddComissionsCmd(TransferEvent transferEvent) {
        log.info("inicio consumo de evento transferEvent: {}", transferEvent);

        switch (transferEvent.getStatus()) {
            case PROCESSING -> {
                try {
                    final TransferDom transferDom =
                            transferEventMapper.fromEventToDaim(transferEvent);
                    addCommissionsUseCase.execute(transferDom);
                } catch (Exception exception) {
                    log.error("Error en calculo de comisiones", exception);
                    kafkaAddedCommissionsEventAdapter.sendfailedAddedComssionsEvent(transferEvent);
                }
            }
            case FAILED -> {
                final TransferDom transferDom = transferEventMapper.fromEventToDaim(transferEvent);
                addCommissionsUseCase.compensate(transferDom);
            }
            default -> throw new TransferTypeNotSupportedException(
                    "Transferencia con estado no esperado:%s"
                    .formatted(transferEvent.getStatus().name()));
        }
    }
}
