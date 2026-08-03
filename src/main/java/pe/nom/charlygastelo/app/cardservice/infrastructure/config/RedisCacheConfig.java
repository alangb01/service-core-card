package pe.nom.charlygastelo.app.cardservice.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import pe.nom.charlygastelo.app.cardservice.domain.port.cache.CreditCardCachePort;
import pe.nom.charlygastelo.app.cardservice.domain.port.cache.DebitCardCachePort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.cache.RedisCreditCardCacheAdapter;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.cache.RedisDebitCardCacheAdapter;

@Configuration
@RequiredArgsConstructor
public class RedisCacheConfig {


}
