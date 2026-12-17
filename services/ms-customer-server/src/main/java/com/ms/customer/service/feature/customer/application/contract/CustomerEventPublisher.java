package com.ms.customer.service.feature.customer.application.contract;

import com.ms.customer.service.feature.customer.application.event.CustomerEvent;

public interface CustomerEventPublisher {

    void created(CustomerEvent event);

    void updated(CustomerEvent event);

    void deleted(CustomerEvent event);
}