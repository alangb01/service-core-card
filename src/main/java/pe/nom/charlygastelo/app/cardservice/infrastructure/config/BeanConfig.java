package pe.nom.charlygastelo.app.cardservice.infrastructure.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.fasterxml.jackson.databind.ObjectMapper;

import pe.nom.charlygastelo.app.cardservice.application.usecase.*;
import pe.nom.charlygastelo.app.cardservice.domain.port.*;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.CardRepositoryAdapter;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.ReactiveCardRepository;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.persistence.mapper.CardPersistenceMapper;
import pe.nom.charlygastelo.app.cardservice.infrastructure.cache.RedisCardCacheAdapter;

@Configuration
public class BeanConfig {

    @Bean
    @Primary
    public ReactiveRedisTemplate<String, String> reactiveRedisTemplate(
            ReactiveRedisConnectionFactory factory) {

        RedisSerializationContext<String, String> context =
                RedisSerializationContext.<String, String>newSerializationContext(
                        new StringRedisSerializer()
                ).value(new StringRedisSerializer()).build();

        return new ReactiveRedisTemplate<>(factory, context);
    }

    @Bean
    public CardCachePort customerCachePort(
            ReactiveRedisTemplate<String, String> redis,
            ObjectMapper mapper) {

        return new RedisCardCacheAdapter(redis, mapper);
    }

    @Bean
    public CardRepositoryPort cardRepositoryPort(ReactiveCardRepository repository, CardPersistenceMapper mapper) {
        return new CardRepositoryAdapter(repository, mapper);
    }


    @Bean
    public GetCardUseCase getCardUseCase(CardRepositoryPort repository, CardCachePort cache) {
        return new GetCardUseCase(repository, cache);
    }

//    @Bean
//    public UpdateCardStatusUseCase updateCardStatusUseCase(CardRepositoryPort repository, CardEventProducer eventPublisher) {
//        return new UpdateCardStatusUseCase(repository, eventPublisher);
//    }

    @Bean
    public ListCardsUseCase listCardsUseCase(CardRepositoryPort repository, CardCachePort cache) {
        return new ListCardsUseCase(repository, cache);
    }

    @Bean
    public CreateCardUseCase createCardUseCase(CardRepositoryPort cardRepository,
                                               CardCachePort cache,
                                               AccountClientPort accountClient,
                                               CardProducerPort producer,
                                               CreditEventPort creditEventPort,
                                               AccountEventPort accountEventPort,
                                               CustomerEventPort customerEventPort
    ) {
        return new CreateCardUseCase(
                cardRepository,
                cache,
                accountEventPort,
                customerEventPort,
                creditEventPort,
                producer
        );
    }

    @Bean
    public BlockCardUseCase blockCardUseCase(CardRepositoryPort service,
                                               CardProducerPort producer,
                                             CardCachePort cache
    ) {
        return new BlockCardUseCase(service,  producer, cache);
    }

    @Bean
    public DeleteCardUseCase deleteCardUseCase(CardRepositoryPort repository,
                                               CardCachePort cache,
                                               CardProducerPort producer
    ) {
        return new DeleteCardUseCase(repository,  cache, producer);
    }

//    @Bean
//    public ProcessCardPaymentUseCase processCardPaymentUseCase(CardRepositoryPort repository,
//                                                               CardEventProducer eventPublisher) {
//        return new ProcessCardPaymentUseCase(repository, eventPublisher);
//    }
}

