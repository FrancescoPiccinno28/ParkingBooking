package it.unisalento.pas2425.walletservice.configuration;

import it.unisalento.pas2425.walletservice.configuration.AbstractRabbitConfig;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.commands.AllocateTokenCommand;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.commands.ExchangeTokenCommand;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.rollback.ResetCommandWallet;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.rollback.TokenAllocationRollBackCommand;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class RabbitSagaTopicConfig extends AbstractRabbitConfig {

    public static final String SAGA_TOPIC_EXCHANGE_NAME = "saga-topic-exchange";
    public static final String COMMANDS_WALLET_QUEUE = "commands-wallet";
    public static final String COMMANDS_WALLET_ROUTING_KEY_PATTERN = "commands-wallet.#";

    public static final String WALLET_TOKENS_ALLOCATED_ROUTING_KEY = "events-booking.wallet.tokens_allocated";
    public static final String WALLET_BLOCK_TOKENS_FAILED_ROUTING_KEY = "events-booking.wallet.block_tokens_failed";
    public static final String WALLET_CHARGE_FINALIZED_ROUTING_KEY = "events-booking.wallet.charge_finalized";
    public static final String WALLET_CHARGE_FAILED_ROUTING_KEY = "events-booking.wallet.charge_failed";
    public static final String WALLET_COMPENSATED_ROUTING_KEY = "events-booking.wallet.compensated";

    @Bean
    public SimpleRabbitListenerContainerFactory sagaListenerFactory(
            ConnectionFactory cf,
            @Qualifier("jsonSagaMessageConverter") MessageConverter conv
    ) {
        return createFactory(cf, conv);
    }

    @Bean(name = "jsonSagaMessageConverter")
    public MessageConverter jsonSagaMessageConverter() {
        Map<String, Class<?>> mapping = Map.of(
                "it.unisalento.pas2425.bookingservice.contracts.commands.wallet.AllocateTokenCommand", AllocateTokenCommand.class,
                "it.unisalento.pas2425.bookingservice.contracts.commands.wallet.ExchangeTokenCommand", ExchangeTokenCommand.class,
                "it.unisalento.pas2425.bookingservice.contracts.commands.rollback.TokenAllocationRollBackCommand", TokenAllocationRollBackCommand.class,
                "it.unisalento.pas2425.bookingservice.contracts.commands.rollback.ResetCommandWallet", ResetCommandWallet.class
        );
        return createMessageConverter(mapping);
    }

    @Bean(name = "sagaRabbitTemplate")
    public RabbitTemplate sagaRabbitTemplate(
            ConnectionFactory connectionFactory,
            @Qualifier("jsonSagaMessageConverter") MessageConverter converter
    ) {
        return createRabbitTemplate(connectionFactory, converter);
    }

    @Bean
    public TopicExchange sagaTopicExchange() {
        return new TopicExchange(SAGA_TOPIC_EXCHANGE_NAME);
    }

    @Bean
    public Queue commandsWalletQueue() {
        return new Queue(COMMANDS_WALLET_QUEUE, true, false, false);
    }

    @Bean
    public Binding bindingCommandsWallet(
            Queue commandsWalletQueue,
            TopicExchange sagaTopicExchange
    ) {
        return BindingBuilder.bind(commandsWalletQueue)
                .to(sagaTopicExchange)
                .with(COMMANDS_WALLET_ROUTING_KEY_PATTERN);
    }
}