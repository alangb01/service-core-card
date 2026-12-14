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
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.CreateDebitCardCommand;
import pe.nom.charlygastelo.app.cardservice.application.usecase.command.UpdateDebitCardCommand;
import pe.nom.charlygastelo.app.cardservice.domain.exception.BusinessException;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.CreateDebitCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.DeleteDebitCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.FindDebitCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.UpdateDebitCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.domain.model.DebitCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.ApiResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.DebitCardCreateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.CreditCardResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.DebitCardResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.request.DebitCardUpdateRequest;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper.DebitCardRestMapper;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/debit-cards")
@RequiredArgsConstructor
@Slf4j
public class DebitCardController {

    private final CreateDebitCardUseCase createDebitCardUseCase;
    private final FindDebitCardUseCase findDebitCardUseCase;
    private final UpdateDebitCardUseCase updateDebitCardUseCase;
    private final DeleteDebitCardUseCase deleteDebitCardUseCase;

    private final DebitCardRestMapper mapper;

    @PostMapping
    public Single<ResponseEntity<ApiResponse<DebitCardResponse>>> create(
            @Valid @RequestBody DebitCardCreateRequest debitCardRequest,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        log.info("Creating debit card. customerId={}, accountId={}",
                debitCardRequest.customerId(), debitCardRequest.accountId());

        DebitCard debitCard=mapper.toDebitCardDomain(debitCardRequest);
        System.out.println(debitCard);

        return createDebitCardUseCase.execute(debitCard, token)
                .map(data -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(ApiResponse.<DebitCardResponse>builder()
                                .code("DEBIT_CARD_CREATED")
                                .message("Debit card created successfully.")
                                .data(mapper.toDebitCardResponse(data))
                                .timestamp(Instant.now())
                                .build()));
    }

    @GetMapping
    public Single<ResponseEntity<ApiResponse<List<DebitCardResponse>>>> findAll() {
        log.debug("Finding all debit cards.");

        return findDebitCardUseCase.findAll()
                .map(data -> ResponseEntity.ok(
                        ApiResponse.<List<DebitCardResponse>>builder()
                                .code("DEBIT_CARDS_FOUND")
                                .message("Debit cards retrieved successfully.")
                                .data(data.stream().map(mapper::toDebitCardResponse).collect(Collectors.toList()))
                                .timestamp(Instant.now())
                                .build()));
    }

    @GetMapping("/{id}")
    public Single<ResponseEntity<ApiResponse<DebitCardResponse>>> findById(
            @PathVariable String id) {
        log.debug("Finding debit card by id. cardId={}", id);
        return findDebitCardUseCase.findById(id)
                .map(data -> ResponseEntity.ok(
                        ApiResponse.<DebitCardResponse>builder()
                                .code("DEBIT_CARD_FOUND")
                                .message("Debit card retrieved successfully.")
                                .data(mapper.toDebitCardResponse(data))
                                .timestamp(Instant.now())
                                .build()))
                .switchIfEmpty(Single.error(new BusinessException("Debit card not found.")));
    }

    @GetMapping("/customer/{customerId}")
    public Single<ResponseEntity<ApiResponse<List<DebitCardResponse>>>> findByCustomerId(
            @PathVariable String customerId) {

        log.debug("Finding debit cards by customerId. customerId={}", customerId);

        return findDebitCardUseCase.findByCustomerId(customerId)
                .map(data -> ResponseEntity.ok(
                        ApiResponse.<List<DebitCardResponse>>builder()
                                .code("DEBIT_CARDS_FOUND_BY_CUSTOMER")
                                .message("Debit cards retrieved by customer successfully.")
                                .data(data.stream().map(mapper::toDebitCardResponse).collect(Collectors.toList()))
                                .timestamp(Instant.now())
                                .build()));
    }

    @GetMapping("/account/{accountId}")
    public Single<ResponseEntity<ApiResponse<DebitCardResponse>>> findByAccountId(
            @PathVariable String accountId) {

        log.debug("Finding debit card by accountId. accountId={}", accountId);

        return findDebitCardUseCase.findByAccountId(accountId)
                .map(data -> ResponseEntity.ok(
                        ApiResponse.<DebitCardResponse>builder()
                                .code("DEBIT_CARD_FOUND_BY_ACCOUNT")
                                .message("Debit card retrieved by account successfully.")
                                .data(mapper.toDebitCardResponse(data))
                                .timestamp(Instant.now())
                                .build()))
                .switchIfEmpty(Single.error(new BusinessException("Debit card not found.")));
    }

    @PutMapping("/{id}")
    public Single<ResponseEntity<ApiResponse<DebitCardResponse>>> update(
            @PathVariable String id,
            @Valid @RequestBody DebitCardUpdateRequest request) {

        log.info("Updating debit card. cardId={}", id);

        DebitCard cmd=mapper.toDebitCardDomain(request);
        return updateDebitCardUseCase.update(id, cmd)
                .map(data -> ResponseEntity.ok(
                        ApiResponse.<DebitCardResponse>builder()
                                .code("DEBIT_CARD_UPDATED")
                                .message("Debit card updated successfully.")
                                .data(mapper.toDebitCardResponse(data))
                                .timestamp(Instant.now())
                                .build()));
    }

    @DeleteMapping("/{id}")
    public Single<ResponseEntity<ApiResponse<Void>>> delete(@PathVariable String id) {
        log.info("Deleting debit card. cardId={}", id);

        return deleteDebitCardUseCase.delete(id)
                .andThen(Single.just(ResponseEntity.ok(
                        ApiResponse.<Void>builder()
                                .code("DEBIT_CARD_DELETED")
                                .message("Debit card deleted successfully.")
                                .timestamp(Instant.now())
                                .build())));
    }

    @GetMapping("/{id}/balance")
    public Single<ResponseEntity<DebitCardResponse>> balance(
            @PathVariable String id) {

        return Single.error(new RuntimeException("Not implemented"));
    }
}