package org.pires.springstudy.service;

import org.springframework.context.ApplicationEvent;
import org.springframework.stereotype.Component;

import java.time.Clock;


public class PagamentoEvent extends ApplicationEvent {
    public PagamentoEvent(Object source) {
        super(source);
    }

    public PagamentoEvent(Object source, Clock clock) {
        super(source, clock);
    }
}
