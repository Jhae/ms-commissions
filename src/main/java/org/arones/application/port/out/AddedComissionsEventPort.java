package org.arones.application.port.out;

import org.arones.domain.model.TransferDom;

public interface AddedComissionsEventPort {

    void sendAddedComssionsEvent(TransferDom transferDom);

}
