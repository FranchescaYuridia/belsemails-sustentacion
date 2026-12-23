package com.belsemerch.mailing.delivery.infrastructure;

import com.belsemerch.mailing.delivery.application.DispatchDelivery;
import org.springframework.scheduling.annotation.Scheduled;

final class DeliveryWorker {
    private final DispatchDelivery dispatchDelivery;

    DeliveryWorker(DispatchDelivery dispatchDelivery) {
        this.dispatchDelivery = dispatchDelivery;
    }

    @Scheduled(fixedDelayString = "${app.delivery.poll-delay-ms}")
    void tick() {
        for (int count = 0; count < 20; count++) {
            if (!dispatchDelivery.dispatchNext()) {
                break;
            }
        }
    }
}
