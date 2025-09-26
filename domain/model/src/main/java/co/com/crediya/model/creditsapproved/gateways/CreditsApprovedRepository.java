package co.com.crediya.model.creditsapproved.gateways;

import co.com.crediya.model.creditsapproved.CreditsApproved;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface CreditsApprovedRepository {
    Mono<CreditsApproved> updateCreditsApproved (String creditsApprovedId, BigDecimal amountCreditApproved);
    Mono<CreditsApproved> getCreditsApproved (String creditsApprovedId);
}
