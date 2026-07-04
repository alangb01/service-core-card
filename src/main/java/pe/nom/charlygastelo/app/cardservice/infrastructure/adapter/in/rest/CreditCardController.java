package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest;

import io.reactivex.rxjava3.core.Single;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.CreateCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.DeleteCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.FindCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.port.usecase.UpdateCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.ApiResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.CreateCreditCardRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.CreditCardResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.UpdateCreditCardRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper.CardRestMapper;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/credit-cards")
@RequiredArgsConstructor
@Slf4j
public class CreditCardController {

    private final CreateCreditCardUseCase createCreditCardUseCase;
    private final FindCreditCardUseCase findCreditCardUseCase;
    private final UpdateCreditCardUseCase updateCreditCardUseCase;
    private final DeleteCreditCardUseCase deleteCreditCardUseCase;

    private final CardRestMapper mappper;

    @PostMapping
    public Single<ResponseEntity<ApiResponse<CreditCardResponse>>> create(
            @Valid @RequestBody CreateCreditCardRequest request) {

        log.info("Creating credit card. customerId={}, creditId={}",
                request.customerId(), request.creditId());

        CreditCard creditCard = mappper.toCreditCard(request);

        return createCreditCardUseCase.create(creditCard)
                .map(data -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(ApiResponse.<CreditCardResponse>builder()
                                .code("CREDIT_CARD_CREATED")
                                .message("Credit card created successfully.")
                                .data(mappper.toCreditCardResponse(data))
                                .timestamp(Instant.now())
                                .build()));
    }

    @GetMapping
    public Single<ResponseEntity<ApiResponse<List<CreditCardResponse>>>> findAll() {
        log.debug("Finding all credit cards.");

        return findCreditCardUseCase.findAll()
                .map(data -> ResponseEntity.ok(
                        ApiResponse.<List<CreditCardResponse>>builder()
                                .code("CREDIT_CARDS_FOUND")
                                .message("Credit cards retrieved successfully.")
                                .data(data.stream().map(mappper::toCreditCardResponse).collect(Collectors.toList()))
                                .timestamp(Instant.now())
                                .build()));
    }

    @GetMapping("/{id}")
    public Single<ResponseEntity<ApiResponse<CreditCardResponse>>> findById(
            @PathVariable String id) {

        log.debug("Finding credit card by id. cardId={}", id);

        return findCreditCardUseCase.findById(id)
                .map(data -> ResponseEntity.ok(
                        ApiResponse.<CreditCardResponse>builder()
                                .code("CREDIT_CARD_FOUND")
                                .message("Credit card retrieved successfully.")
                                .data(mappper.toCreditCardResponse(data))
                                .timestamp(Instant.now())
                                .build()))
                .switchIfEmpty(Single.error(new BusinessException("Credit card not found.")));
    }

    @GetMapping("/customer/{customerId}")
    public Single<ResponseEntity<ApiResponse<List<CreditCardResponse>>>> findByCustomerId(
            @PathVariable String customerId) {

        return findCreditCardUseCase.findByCustomerId(customerId)
                .map(data -> ResponseEntity.ok(
                        ApiResponse.<List<CreditCardResponse>>builder()
                                .code("CREDIT_CARDS_FOUND_BY_CUSTOMER")
                                .message("Credit cards retrieved by customer successfully.")
                                .data(data.stream().map(mappper::toCreditCardResponse).collect(Collectors.toList()))
                                .timestamp(Instant.now())
                                .build()));
    }

    @GetMapping("/credit/{creditId}")
    public Single<ResponseEntity<ApiResponse<CreditCardResponse>>> findByCreditId(
            @PathVariable String creditId) {

        return findCreditCardUseCase.findByCreditId(creditId)
                .map(data -> ResponseEntity.ok(
                        ApiResponse.<CreditCardResponse>builder()
                                .code("CREDIT_CARD_FOUND_BY_CREDIT")
                                .message("Credit card retrieved by credit successfully.")
                                .data(mappper.toCreditCardResponse(data))
                                .timestamp(Instant.now())
                                .build()));

    }

    @PutMapping("/{id}")
    public Single<ResponseEntity<ApiResponse<CreditCardResponse>>> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateCreditCardRequest request) {

        CreditCard updateCreditCard = mappper.toCreditCard(request);
        return updateCreditCardUseCase.update(id, updateCreditCard)
                .map(data -> ResponseEntity.ok(
                        ApiResponse.<CreditCardResponse>builder()
                                .code("CREDIT_CARD_UPDATED")
                                .message("Credit card updated successfully.")
                                .data(mappper.toCreditCardResponse(data))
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
}