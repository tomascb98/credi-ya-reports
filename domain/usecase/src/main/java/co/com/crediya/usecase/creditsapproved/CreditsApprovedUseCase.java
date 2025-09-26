package co.com.crediya.usecase.creditsapproved;

import co.com.crediya.model.creditsapproved.CreditsApproved;
import co.com.crediya.model.creditsapproved.gateways.CreditsApprovedRepository;
import co.com.crediya.model.exceptions.CreditsApprovedNotFoundException;
import co.com.crediya.model.exceptions.InvalidCreditsDataException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class CreditsApprovedUseCase {

    private final CreditsApprovedRepository creditsApprovedRepository;

    /**
     * Actualiza el contador de créditos aprobados y la cantidad total
     * @param creditsApprovedId ID del registro de créditos aprobados
     * @param amountCreditApproved Monto del crédito aprobado
     * @return Mono<CreditsApproved> con los datos actualizados
     */
    public Mono<CreditsApproved> updateCreditsApproved(String creditsApprovedId, BigDecimal amountCreditApproved) {
        return Mono.defer(() -> {
            validateCreditsApprovedId(creditsApprovedId);
            validateAmount(amountCreditApproved);
            return creditsApprovedRepository.updateCreditsApproved(creditsApprovedId, amountCreditApproved);
        })
        .onErrorMap(InvalidCreditsDataException.class, 
            ex -> new InvalidCreditsDataException("Datos de entrada inválidos: " + ex.getMessage(), ex))
        .onErrorMap(throwable -> !(throwable instanceof InvalidCreditsDataException),
            throwable -> new CreditsApprovedNotFoundException(
                "Error al actualizar créditos aprobados: " + throwable.getMessage(), throwable));
    }

    /**
     * Obtiene los datos de créditos aprobados por ID
     * @param creditsApprovedId ID del registro de créditos aprobados
     * @return Mono<CreditsApproved> con los datos obtenidos
     */
    public Mono<CreditsApproved> getCreditsApproved(String creditsApprovedId) {
        return Mono.defer(() -> {
            validateCreditsApprovedId(creditsApprovedId);
            return creditsApprovedRepository.getCreditsApproved(creditsApprovedId);
        })
        .switchIfEmpty(Mono.error(new CreditsApprovedNotFoundException(
                "No se encontraron créditos aprobados con ID: " + creditsApprovedId)))
        .onErrorMap(InvalidCreditsDataException.class, 
            ex -> new InvalidCreditsDataException("ID inválido: " + ex.getMessage(), ex))
        .onErrorMap(throwable -> !(throwable instanceof CreditsApprovedNotFoundException) && 
                              !(throwable instanceof InvalidCreditsDataException),
            throwable -> new CreditsApprovedNotFoundException(
                "Error al obtener créditos aprobados: " + throwable.getMessage(), throwable));
    }

    /**
     * Valida que el ID no sea nulo o vacío de forma reactiva
     */
    private void validateCreditsApprovedId(String creditsApprovedId) {
        if (creditsApprovedId == null || creditsApprovedId.trim().isEmpty()) {
            throw new InvalidCreditsDataException("El ID de créditos aprobados no puede ser nulo o vacío");
        }
    }

    /**
     * Valida que el monto sea válido de forma reactiva
     */
    private void validateAmount(BigDecimal amountCreditApproved) {
        if (amountCreditApproved == null) {
            throw new InvalidCreditsDataException("El monto del crédito no puede ser nulo");
        }
        if (amountCreditApproved.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidCreditsDataException("El monto del crédito debe ser mayor a cero");
        }
    }

}
