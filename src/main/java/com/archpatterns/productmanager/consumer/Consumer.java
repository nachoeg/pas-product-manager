package com.archpatterns.productmanager.consumer;

import com.archpatterns.productmanager.dto.DataQueue;
import com.archpatterns.productmanager.publisher.Publisher;
import com.archpatterns.productmanager.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class Consumer {
    private final Publisher publisher;
    private final ProductService productService;

    @RabbitListener(queues = "${rabbitmq.queue.name.check-stock}", concurrency = "${listener.concurrency}")
    public void receiveCheckStock(@Payload DataQueue data) {
        log.info("Consumidor recibiendo mensaje desde Check Stock: {}", data);
        //busco el producto
        var product = productService.productFindById(data.getProdId());
        //verifico si existe la cantidad pedida
        if ((product.getStock() - data.getQuantity()) >= 0) {
            //hay stock, decremento esa cantidad
            productService.comprarProd(data.getQuantity(), data.getProdId());
            //cargo id del vendedor en data para delivery order
            data.setSellerId(product.getUser().getId());
            //publico en la cola check money
            publisher.sendCheckMoney(data);
            log.info("Finalizo correctamente el consumidor check stock aprobando la compra de productId: {}", data.getProdId());
        } else {
            //no hay stock se rechaza la compra
            publisher.sendRejectCheckout(data);
            log.info("Finalizo correctamente el consumidor check stock rechazando la compra de productId: {}", data.getProdId());
        }
    }

    @RabbitListener(queues = "${rabbitmq.queue.name.reset-stock}", concurrency = "${listener.concurrency}")
    public void receiveResetStock(@Payload DataQueue data) {
        log.info("Consumidor recibiendo mensaje desde Reset Stock: {}", data);
        var product = productService.sagaDevolucionProd(data.getQuantity(), data.getProdId());
        log.info("Se restablecio exitosamente el stock del productId: {}", product.getId());
    }
}
