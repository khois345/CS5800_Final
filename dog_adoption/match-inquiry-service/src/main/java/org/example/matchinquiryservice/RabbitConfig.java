package org.example.matchinquiryservice;

import org.example.matchinquiryservice.inquiry.InquiryPublisher;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    /** Every subscriber's queue binds to this exchange and gets its own copy of each inquiry. */
    @Bean
    public FanoutExchange inquiriesExchange() {
        return new FanoutExchange(InquiryPublisher.EXCHANGE);
    }

    /** Send messages as JSON so the worker needs none of our Java classes. */
    @Bean
    public MessageConverter jsonMessages() {
        return new JacksonJsonMessageConverter();
    }
}
