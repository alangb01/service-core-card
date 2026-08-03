package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.event.mapper;

import java.math.BigDecimal;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pe.nom.charlygastelo.app.cardservice.domain.model.Transaction;
import pe.nom.charlygastelo.app.cardservice.domain.model.TransactionType;
import pe.nom.charlygastelo.app.shared.avro.dto.TransactionCreatedEvent;


@Component
@Slf4j
public class TransactionEventConsumerMapper {
    public Transaction toDomain(TransactionCreatedEvent event){

        return new Transaction(
                event.getTransactionId().toString(),
                event.getCustomerId().toString(),
                value(event.getSourceProductType()),
                value(event.getTargetProductType()),
                value(event.getSourceProductId()),
                value(event.getTargetProductId()),
                safeValueOf(event.getTransactionType().toString()),
                BigDecimal.valueOf(event.getAmount()),
                BigDecimal.valueOf(event.getCommission()),

                event.getDescription().toString(),
                null
        );
    }

    private String value(CharSequence value){
        if(value==null || value.isEmpty()){
            return "";
        }
        return value.toString();
    }

    public TransactionType safeValueOf(String raw) {
        try {
            return TransactionType.valueOf(raw);
        } catch (Exception ex) {
            log.warn("Unknown transaction type in context: {}", raw);
            return TransactionType.OTHER;
        }
    }

}
