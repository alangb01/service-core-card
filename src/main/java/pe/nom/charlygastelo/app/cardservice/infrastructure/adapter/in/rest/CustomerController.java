package pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest;

import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.FindCreditCardUseCase;
import pe.nom.charlygastelo.app.cardservice.application.usecase.usecase.FindDebitCardUseCase;
import pe.nom.charlygastelo.app.cardservice.domain.model.CreditCard;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.ActiveCreditCardResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.CreditCardResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.dto.response.DebitCardResponse;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper.CreditCardRestMapper;
import pe.nom.charlygastelo.app.cardservice.infrastructure.adapter.in.rest.mapper.DebitCardRestMapper;

import java.util.List;

@RestController
@RequestMapping("/api/customers/{customerId}")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class CustomerController {
    private final FindCreditCardUseCase listCreditCardsUseCase;
    private final FindDebitCardUseCase listDebitCardUseCase;
    private final CreditCardRestMapper creditCardRestMapper;
    private final DebitCardRestMapper debitCardRestMapper;

    @GetMapping("/credit-cards")
    public Single<List<CreditCardResponse>> listCreditCardsByCustomer(
            @PathVariable String id) {

        return listCreditCardsUseCase.findByCustomerId(id)
                .map(list->list.stream().map(creditCardRestMapper::toCreditCardResponse).toList());
    }

    @GetMapping("/credit-cards/active")
    public Single<ActiveCreditCardResponse> hasActiveCreditCard(
            @PathVariable String customerId) {

        return listCreditCardsUseCase.findByCustomerId(customerId)
                .map(cards -> {
                    boolean hasActive = cards.stream()
                            .anyMatch(CreditCard::isActive);
                    return new ActiveCreditCardResponse(hasActive);
                });
    }

    @GetMapping("/debit-cards")
    public Single<List<DebitCardResponse>> listDebitCardsByCustomer(
            @PathVariable String id) {

        return listDebitCardUseCase.findByCustomerId(id)
                .map(list->list.stream().map(debitCardRestMapper::toDebitCardResponse).toList());
    }
}