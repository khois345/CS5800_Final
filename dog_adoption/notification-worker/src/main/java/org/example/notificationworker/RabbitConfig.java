package org.example.notificationworker;

import org.example.notificationworker.listen.AuditListener;
import org.example.notificationworker.listen.NotifyListener;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Pattern: Observer (publish-subscribe through RabbitMQ).
 * Why: each subscriber has its own durable queue bound to the "inquiries" fanout exchange, so every
 * subscriber gets its own copy of each inquiry, and a new subscriber needs no change to the publisher.
 * The broker sits between the services (Mediator): match-inquiry-service never calls this worker.
 */
@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "inquiries";

    @Bean
    public FanoutExchange inquiriesExchange() {
        return new FanoutExchange(EXCHANGE);
    }

    @Bean
    public Queue notifyQueue() {
        return new Queue(NotifyListener.QUEUE); // durable: waits while the worker is down
    }

    @Bean
    public Queue auditQueue() {
        return new Queue(AuditListener.QUEUE);
    }

    @Bean
    public Binding notifyBinding(Queue notifyQueue, FanoutExchange inquiriesExchange) {
        return BindingBuilder.bind(notifyQueue).to(inquiriesExchange);
    }

    @Bean
    public Binding auditBinding(Queue auditQueue, FanoutExchange inquiriesExchange) {
        return BindingBuilder.bind(auditQueue).to(inquiriesExchange);
    }

    @Bean
    public MessageConverter jsonMessages() {
        return new JacksonJsonMessageConverter();
    }
}
