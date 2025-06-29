package com.archpatterns.productmanager.consumer;

import com.archpatterns.productmanager.dto.Listdata;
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
    public void receiveCheckStock(@Payload Listdata data) {
        log.info("Consumidor recibiendo mensaje desde Check Stock: {}", data);
        //hay stock comprar
        var result = !data.getListData().isEmpty() && productService.siHayStockComprar(data);
        if (result) {
            publisher.sendCheckMoney(data);
        } else {
            publisher.sendRejectCheckout(data);
        }
        log.info("Finalizo correctamente el consumidor check stock {} la compra de: {}",
                result ? "aprobando" : "rechazando", data);
    }

    @RabbitListener(queues = "${rabbitmq.queue.name.reset-stock}", concurrency = "${listener.concurrency}")
    public void receiveResetStock(@Payload Listdata data) {
        log.info("Consumidor recibiendo mensaje desde Reset Stock: {}", data);
        data.getListData().forEach(d -> productService.sagaDevolucionProd(d.getQuantity(), d.getProdId()));
        log.info("Se restablecio exitosamente el stock de productos: {}", data);
    }
}
