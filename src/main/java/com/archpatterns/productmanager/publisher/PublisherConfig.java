package com.archpatterns.productmanager.publisher;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;

@Configuration
public class PublisherConfig {

    @Value("${rabbitmq.queue.name.check-money}")
    private String nameCheckMoney;

    @Value("${rabbitmq.queue.name.reject-checkout}")
    private String nameRejectCheckout;

    @Value("${rabbitmq.queue.name.check-stock}")
    private String nameCheckStock;

    @Value("${rabbitmq.queue.name.reset-stock}")
    private String nameResetStock;

    @Bean("check-money")
    public Queue queueCheckMoney() {
        return new Queue(nameCheckMoney);
    }

    @Bean("reject-checkout")
    public Queue queueRejectCheckout() {
        return new Queue(nameRejectCheckout);
    }

    @Bean("check-stock")
    public Queue queueCheckStock() {
        return new Queue(nameCheckStock);
    }

    @Bean("reset-stock")
    public Queue queueResetStock() {
        return new Queue(nameResetStock);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }

}
