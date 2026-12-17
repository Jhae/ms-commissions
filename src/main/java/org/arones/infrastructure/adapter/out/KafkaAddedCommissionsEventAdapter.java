package org.arones.infrastructure.adapter.out;

import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import org.arones.application.port.out.AddedComissionsEventPort;
import org.arones.domain.model.TransferDom;
import org.arones.infrastructure.adapter.TransferEventMapper;
import org.arones.transfers.events.Status;
import org.arones.transfers.events.TransferEvent;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;

@ApplicationScoped
@Slf4j
public class KafkaAddedCommissionsEventAdapter implements AddedComissionsEventPort {

    private final TransferEventMapper transferEventMapper;
    private final Emitter<TransferEvent> addedComissionsEventEmitter;

    public KafkaAddedCommissionsEventAdapter(
            @Channel("added-commissions-event-out")
            Emitter<TransferEvent> addedComissionsEventEmitter,
            TransferEventMapper transferEventMapper
    ) {
        this.transferEventMapper = transferEventMapper;
        this.addedComissionsEventEmitter = addedComissionsEventEmitter;
    }

    @Override
    public void sendAddedComssionsEvent(TransferDom transferDom) {
        log.info("incia metodo para enviar evento added-comissions-event - transferDom: {}",
                transferDom);

        final TransferEvent transferEvent = transferEventMapper.fromDomainToEvent(transferDom);
        final OutgoingKafkaRecordMetadata<String> key = OutgoingKafkaRecordMetadata
                .<String>builder()
                .withKey(transferDom.trx().toString())
                .build();
        log.info("se envia evento transferEvent: {}", transferEvent);
        addedComissionsEventEmitter.send(Message.of(transferEvent).addMetadata(key));
    }

    public void sendfailedAddedComssionsEvent(TransferEvent transferEvent) {
        log.info("incia enviar Failed evento added-comissions-event - TransferEvent: {}",
                transferEvent);

        transferEvent.setStatus(Status.FAILED);
        final OutgoingKafkaRecordMetadata<String> key = OutgoingKafkaRecordMetadata
                .<String>builder()
                .withKey(transferEvent.getTrx().toString())
                .build();
        log.info("se envia Failed evento - transferEvent: {}", transferEvent);
        addedComissionsEventEmitter.send(Message.of(transferEvent).addMetadata(key));
    }
}
