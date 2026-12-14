package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest;

import io.reactivex.rxjava3.core.Single;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.*;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.CreateCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.DeleteCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.FindCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.UpdateCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.CreditCardCreateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.CreditCardUpdateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.ApiResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.CreditCardResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper.CreditCardRestMapper;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/credit-cards")
@RequiredArgsConstructor
@Slf4j
public class CreditCardController {

    private final CreateCreditCardUseCase createCreditCardUseCase;
    private final FindCreditCardUseCase findCreditCardUseCase;
    private final UpdateCreditCardUseCase updateCreditCardUseCase;
    private final DeleteCreditCardUseCase deleteCreditCardUseCase;
    private final CreditCardRestMapper mapper;

    @PostMapping
    public Single<ResponseEntity<ApiResponse<CreditCardResponse>>> create(
            @Valid @RequestBody CreditCardCreateRequest creditCardRequest,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token
        ) {

        log.info("Creating credit card. customerId={}",
                creditCardRequest.customerId());

        CreditCard creditCard = mapper.toCreditCardDomain(creditCardRequest);
        return createCreditCardUseCase.execute(creditCard, token)
                .map(card -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(ApiResponse.<CreditCardResponse>builder()
                                .code("CREDIT_CARD_CREATED")
                                .message("Credit card created successfully.")
                                .data(mapper.toCreditCardResponse(card))
                                .timestamp(Instant.now())
                                .build()));
    }

    @GetMapping
    public Single<ResponseEntity<ApiResponse<List<CreditCardResponse>>>> findAll() {
        log.debug("Finding all credit cards.");

        return findCreditCardUseCase.findAll()
                .map(cards -> ResponseEntity.ok(
                        ApiResponse.<List<CreditCardResponse>>builder()
                                .code("CREDIT_CARDS_FOUND")
                                .message("Credit cards retrieved successfully.")
                                .data(cards.stream()
                                        .map(mapper::toCreditCardResponse)
                                        .collect(Collectors.toList()))
                                .timestamp(Instant.now())
                                .build()));
    }

    @GetMapping("/{id}")
    public Single<ResponseEntity<ApiResponse<CreditCardResponse>>> findById(@PathVariable String id) {

        log.debug("Finding credit card by id. cardId={}", id);

        return findCreditCardUseCase.findById(id)
                .map(card -> ResponseEntity.ok(
                        ApiResponse.<CreditCardResponse>builder()
                                .code("CREDIT_CARD_FOUND")
                                .message("Credit card retrieved successfully.")
                                .data(mapper.toCreditCardResponse(card))
                                .timestamp(Instant.now())
                                .build()))
                .switchIfEmpty(Single.error(new BusinessException("Credit card not found.")));
    }

    @PutMapping("/{id}")
    public Single<ResponseEntity<ApiResponse<CreditCardResponse>>> update(
            @PathVariable String id,
            @Valid @RequestBody CreditCardUpdateRequest creditCardrequest) {

        CreditCard cardRequest = mapper.toCreditCardDomain(creditCardrequest);
        return updateCreditCardUseCase.update(id, cardRequest)
                .map(card -> ResponseEntity.ok(
                        ApiResponse.<CreditCardResponse>builder()
                                .code("CREDIT_CARD_UPDATED")
                                .message("Credit card updated successfully.")
                                .data(mapper.toCreditCardResponse(card))
                                .timestamp(Instant.now())
                                .build()));
    }

    @DeleteMapping("/{id}")
    public Single<ResponseEntity<ApiResponse<Void>>> delete(@PathVariable String id) {

        return deleteCreditCardUseCase.delete(id)
                .andThen(Single.just(ResponseEntity.ok(
                        ApiResponse.<Void>builder()
                                .code("CREDIT_CARD_DELETED")
                                .message("Credit card deleted successfully.")
                                .timestamp(Instant.now())
                                .build())));
    }

    @GetMapping("/{id}/balance")
    public Single<ResponseEntity<CreditCardResponse>> balance(
            @PathVariable String id) {

        return Single.error(new RuntimeException("Not implemented"));
    }
}
