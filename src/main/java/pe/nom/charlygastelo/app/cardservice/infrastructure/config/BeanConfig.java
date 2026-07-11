package pe.nom.charlygastelo.app.cardservice.infrastructure.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import pe.nom.charlygastelo.app.cardservice.application.usecase.CreateCreditCardUseCaseService;
import pe.nom.charlygastelo.app.cardservice.domain.port.cache.CreditCardCachePort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.cache.RedisCreditCardCacheAdapter;

@Configuration
public class BeanConfig {

}

