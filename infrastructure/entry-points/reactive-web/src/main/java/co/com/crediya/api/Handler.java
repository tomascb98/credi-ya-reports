package co.com.crediya.api;

import co.com.crediya.api.dto.CreditAmountResponse;
import co.com.crediya.api.dto.CreditCountResponse;
import co.com.crediya.model.creditsapproved.CreditsApproved;
import co.com.crediya.usecase.creditsapproved.CreditsApprovedUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class Handler {
    
    private final CreditsApprovedUseCase creditsApprovedUseCase;
    
    public Mono<ServerResponse> getCreditCount(ServerRequest serverRequest) {
        log.info("Getting total credit count");
        
        String creditsApprovedId = "global-credits-counter";
        
        return creditsApprovedUseCase.getCreditsApproved(creditsApprovedId)
                .map(creditsApproved -> CreditCountResponse.builder()
                        .totalCount(creditsApproved.getApprovedCreditsCount())
                        .message("Total approved credits count retrieved successfully")
                        .build())
                .switchIfEmpty(Mono.just(CreditCountResponse.builder()
                        .totalCount(0L)
                        .message("No credits approved yet")
                        .build()))
                .flatMap(response -> ServerResponse.ok().bodyValue(response))
                .doOnError(error -> log.error("Error getting credit count: {}", error.getMessage()))
                .onErrorResume(error -> ServerResponse.badRequest()
                        .bodyValue(CreditCountResponse.builder()
                                .totalCount(0L)
                                .message("Error retrieving credit count: " + error.getMessage())
                                .build()));
    }
    
    public Mono<ServerResponse> getCreditAmount(ServerRequest serverRequest) {
        log.info("Getting total credit amount");
        
        String creditsApprovedId = "global-credits-counter";
        
        return creditsApprovedUseCase.getCreditsApproved(creditsApprovedId)
                .map(creditsApproved -> CreditAmountResponse.builder()
                        .totalAmount(creditsApproved.getCreditsAmount())
                        .message("Total approved credits amount retrieved successfully")
                        .build())
                .switchIfEmpty(Mono.just(CreditAmountResponse.builder()
                        .totalAmount(BigDecimal.ZERO)
                        .message("No credits approved yet")
                        .build()))
                .flatMap(response -> ServerResponse.ok().bodyValue(response))
                .doOnError(error -> log.error("Error getting credit amount: {}", error.getMessage()))
                .onErrorResume(error -> ServerResponse.badRequest()
                        .bodyValue(CreditAmountResponse.builder()
                                .totalAmount(BigDecimal.ZERO)
                                .message("Error retrieving credit amount: " + error.getMessage())
                                .build()));
    }
}
