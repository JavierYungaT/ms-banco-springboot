package com.banco.clientes.config;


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

    @Value("${app.rabbitmq.routing-key.cliente-creado}")
    private String clienteCreadoRoutingKey;

    @Value("${app.rabbitmq.routing-key.cliente-actualizado}")
    private String clienteActualizadoRoutingKey;

    @Value("${app.rabbitmq.routing-key.cliente-eliminado}")
    private String clienteEliminadoRoutingKey;

    // Exchange tipo Topic → permite routing flexible con wildcards
    @Bean
    public TopicExchange bancaExchange() {
        return new TopicExchange(exchange);
    }

    // Cola donde ms-cuentas escuchará los eventos de cliente
    @Bean
    public Queue clienteEventosQueue() {
        return QueueBuilder.durable(clienteEventosQueue).build();
    }

    // Binding: cola + exchange + routing key creado
    @Bean
    public Binding bindingClienteCreado() {
        return BindingBuilder
                .bind(clienteEventosQueue())
                .to(bancaExchange())
                .with(clienteCreadoRoutingKey);
    }

    // Binding: cola + exchange + routing key actualizado
    @Bean
    public Binding bindingClienteActualizado() {
        return BindingBuilder
                .bind(clienteEventosQueue())
                .to(bancaExchange())
                .with(clienteActualizadoRoutingKey);
    }

    // Binding: cola + exchange + routing key eliminado
    @Bean
    public Binding bindingClienteEliminado() {
        return BindingBuilder
                .bind(clienteEventosQueue())
                .to(bancaExchange())
                .with(clienteEliminadoRoutingKey);
    }

    // Convierte los mensajes a JSON automáticamente
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // RabbitTemplate con el converter JSON configurado
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }
}