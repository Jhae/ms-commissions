package org.arones.infrastructure.adapter;

import java.time.OffsetDateTime;

import org.arones.domain.model.ComissionDom;
import org.arones.domain.model.TransferDom;
import org.arones.transfers.events.TransferEvent;
import org.arones.transfers.events.TransferEventCommission;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;


@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA)
public interface TransferEventMapper {

    TransferEvent fromDomainToEvent(TransferDom transferDom);
    default String createdAt(OffsetDateTime createdAt) {
        return createdAt == null ? null : createdAt.toString();
    }
    TransferEventCommission fromDomainComissionToEvent(ComissionDom commissions);

    TransferDom fromEventToDaim(TransferEvent transferEvent);
    ComissionDom fromEventComissionToDomain(TransferEventCommission transferEventCommission);
    default OffsetDateTime createdAt(String createdAt) {
        return createdAt == null ? null : OffsetDateTime.parse(createdAt);
    }
}
