package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import pe.nom.charlygastelo.app.cardservice.application.usecase.CreateCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.DeleteCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.GetCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.ListCardsUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.model.Card;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.CardResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.CreateCardRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper.CardRestMapper;

@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
public class CardController {
    private final CreateCardUseCase createCardUseCase;
    private final GetCardUseCase getCardUseCase;
    private final ListCardsUseCase listCardsUseCase;
    private final DeleteCardUseCase deleteCardUseCase;
    private final CardRestMapper restMapper;

    @PostMapping
    public Single<ResponseEntity<CardResponse>> create(@RequestBody CreateCardRequest request) {
        Card card = restMapper.toDomain(request);
        return createCardUseCase.execute(card)
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(restMapper.toResponse(saved)));
    }

//    @PatchMapping("/{id}/status")
//    public Mono<ResponseEntity<CardResponse>> updateStatus(
//            @PathVariable String id,
//            @RequestBody UpdateCardStatusRequest request
//    ) {
//        return updateCardStatusUseCase.execute(id, request.status())
//                .map(c -> ResponseEntity.ok(restMapper.toResponse(c)))
//                .defaultIfEmpty(ResponseEntity.notFound().build());
//    }
    @GetMapping("/{id}")
    public Single<ResponseEntity<CardResponse>> getById(@PathVariable String id) {
        return getCardUseCase.byId(id)
                .map(a -> ResponseEntity.ok(restMapper.toResponse(a)))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Flowable<CardResponse> list(@RequestParam(required = false) String customerId) {
        return (customerId == null
                ? listCardsUseCase.all()
                : listCardsUseCase.byCustomer(customerId))
                .map(restMapper::toResponse);
    }

//    @PostMapping("/{id}/payments")
//    public Mono<CardTransactionEvent> processPayment(@PathVariable String id,
//                                                     @RequestBody CardPaymentRequest request) {
//        return processCardPaymentUseCase.execute(
//                id,
//                request.transactionType(),
//                request.amount(),
//                request.currency(),
//                request.merchant()
//        );
//    }

    @DeleteMapping("/{id}")
    public Single<ResponseEntity<Object>> delete(@PathVariable String id) {
        return getCardUseCase.byId(id)
                .flatMapSingle(card ->
                        deleteCardUseCase.execute(id)
                                .toSingleDefault(ResponseEntity.<Void>noContent().build())
                ).switchIfEmpty(Single.just(ResponseEntity.notFound().build()));
    }
}