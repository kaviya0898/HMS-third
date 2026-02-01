package com.sharesync.user_service_sharesync.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    private final AwsConfig awsConfig;

    public RabbitMqConfig(AwsConfig awsConfig)
    {
        this.awsConfig=awsConfig;
    }
    @Bean
    public TopicExchange userExchange()
    {
        return new TopicExchange(awsConfig.getUserRegistrationExchnage());
    }
    @Bean
    public Queue userRegistrationQueue()
    {
        return new Queue(awsConfig.getUserRegistrationQueue(),true);
    }
    @Bean
    public Binding userRegistrationBinding()
    {
        return BindingBuilder.bind(userRegistrationQueue())
                .to(userExchange())
                .with(awsConfig.getUserRegistrationRoutingKey());
    }

    @Bean
    public Queue userWelcomeMailQueue()
    {
        return new Queue(awsConfig.getUserWelcomeMailQueue(),true);
    }

    @Bean
    public Binding userWelcomeMailBinding()
    {
        return BindingBuilder.bind(userWelcomeMailQueue())
                .to(userExchange())
                .with(awsConfig.getUserWelcomeMailRoutingKey());
    }
}
