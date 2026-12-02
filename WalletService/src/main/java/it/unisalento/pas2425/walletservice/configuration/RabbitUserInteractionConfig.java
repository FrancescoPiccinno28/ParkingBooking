package it.unisalento.pas2425.walletservice.configuration;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitUserInteractionConfig {

    public static final String INTERACTION_EXCHANGE  = "user.interaction.exchange";
    public static final String INTERACTION_QUEUE     = "user.interaction.queue";


    public static final String ROUTING_ADMIN_UPDATE = "adminUpdate";
    public static final String ROUTING_CREATE_WALLET = "createWallet";

    @Bean
    public TopicExchange interactionExchange() {
        return new TopicExchange(INTERACTION_EXCHANGE, true, false);
    }

    @Bean
    public Queue interactionQueue() {
        return new Queue(INTERACTION_QUEUE, true, false, false);
    }

    @Bean
    public Binding bindingAdminUpdate(Queue interactionQueue, TopicExchange interactionExchange) {
        // bind sul routing key "adminUpdate"
        return BindingBuilder
                .bind(interactionQueue)
                .to(interactionExchange)
                .with(ROUTING_ADMIN_UPDATE);
    }

    @Bean
    public Binding bindingCreateWallet(Queue interactionQueue, TopicExchange interactionExchange) {
        // bind sul routing key "createWallet"
        return BindingBuilder
                .bind(interactionQueue)
                .to(interactionExchange)
                .with(ROUTING_CREATE_WALLET);
    }

    @Bean(name = "simpleMessageConverter")
    public MessageConverter jsonUserInteractionConverter() {
        return new Jackson2JsonMessageConverter();
    }


    //vanno solo ricevuti i messaggi
//    @Bean(name = "userInteractionRabbitTemplate")
//    public RabbitTemplate userInteractionRabbitTemplate(
//            ConnectionFactory connectionFactory,
//            @Qualifier("simpleMessageConverter") MessageConverter jsonMessageConverter
//    ) {
//        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
//        rabbitTemplate.setMessageConverter(jsonMessageConverter);
//        return rabbitTemplate;
//    }




    @Bean(name = "userInteractionListenerFactory")
    public SimpleRabbitListenerContainerFactory userInteractionListenerFactory(
            ConnectionFactory connectionFactory,
            @Qualifier("simpleMessageConverter") MessageConverter messageConverter
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        return factory;
    }

}