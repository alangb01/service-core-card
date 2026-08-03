package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event;

import io.reactivex.rxjava3.core.Completable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.port.event.TransactionEventPort;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event.mapper.CardEventOutMapper;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.out.event.mapper.TransactionEventOutMapper;

@Slf4j
@Component
public class TransactionEventProducer extends BaseEventProducer implements TransactionEventPort {

    private final TransactionEventOutMapper mapper;

    public TransactionEventProducer(
            KafkaTemplate<String, SpecificRecordBase> kafkaTemplate,
            TransactionEventOutMapper mapper
    ) {
        super(kafkaTemplate);
        this.mapper = mapper;
    }


    @Value("${topic.transaction-failed}")
    private String transactionFailedTopic;

    @Override
    public Completable publishTransactionFailed(String transactionId, String customerId, String reason) {
        return publish(
                transactionFailedTopic,
                transactionId,
                mapper.toFailedEvent(transactionId, customerId, reason)
        );
    }


}