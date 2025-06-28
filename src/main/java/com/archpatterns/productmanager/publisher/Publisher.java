package com.archpatterns.productmanager.publisher;

import com.archpatterns.productmanager.dto.DataQueue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableRabbit
public class Publisher {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    @Qualifier("check-money")
    private Queue queueCheckMoney;

    @Autowired
    @Qualifier("reject-checkout")
    private Queue queueRejectCheckout;

    public void sendRejectCheckout(DataQueue data) {
        log.info("Enviando un mensaje a la cola Reject Checkout: {}", data);
        rabbitTemplate.convertAndSend(queueRejectCheckout.getName(), data);
    }

    public void sendCheckMoney(DataQueue data) {
        log.info("Enviando un mensaje a la cola Check Money: {}", data);
        rabbitTemplate.convertAndSend(queueCheckMoney.getName(), data);
    }
}
