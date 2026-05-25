package com.banco.cuentas.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${app.rabbitmq.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.queue.cliente-eventos}")
    private String clienteEventosQueue;

    @Bean
    public TopicExchange bancaExchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Queue clienteEventosQueue() {
        return QueueBuilder.durable(clienteEventosQueue).build();
    }

    // Escucha todos los eventos de cliente con wildcard "cliente.*"
    @Bean
    public Binding bindingClienteEventos() {
        return BindingBuilder
                .bind(clienteEventosQueue())
                .to(bancaExchange())
                .with("cliente.*");
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }
}