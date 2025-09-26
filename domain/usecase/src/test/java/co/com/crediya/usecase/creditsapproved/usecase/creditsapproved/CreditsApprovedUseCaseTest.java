package co.com.crediya.usecase.creditsapproved.usecase.creditsapproved;

import co.com.crediya.model.creditsapproved.CreditsApproved;
import co.com.crediya.model.creditsapproved.gateways.CreditsApprovedRepository;
import co.com.crediya.model.exceptions.CreditsApprovedNotFoundException;
import co.com.crediya.model.exceptions.InvalidCreditsDataException;
import co.com.crediya.usecase.creditsapproved.CreditsApprovedUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditsApprovedUseCaseTest {

    @Mock
    private CreditsApprovedRepository creditsApprovedRepository;

    private CreditsApprovedUseCase creditsApprovedUseCase;

    @BeforeEach
    void setUp() {
        creditsApprovedUseCase = new CreditsApprovedUseCase(creditsApprovedRepository);
    }

    @Test
    void updateCreditsApproved_WithValidInputs_ShouldReturnUpdatedCredits() {
        // Arrange
        String creditsApprovedId = "test-id";
        BigDecimal amountCreditApproved = new BigDecimal("1000.50");
        CreditsApproved expectedCredits = CreditsApproved.builder()
                .id(creditsApprovedId)
                .approvedCreditsCount(5L)
                .creditsAmount(new BigDecimal("5000.00"))
                .updatedAt(Instant.now())
                .build();

        when(creditsApprovedRepository.updateCreditsApproved(creditsApprovedId, amountCreditApproved))
                .thenReturn(Mono.just(expectedCredits));

        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.updateCreditsApproved(creditsApprovedId, amountCreditApproved))
                .expectNext(expectedCredits)
                .verifyComplete();
    }

    @Test
    void updateCreditsApproved_WithNullId_ShouldReturnInvalidCreditsDataException() {
        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.updateCreditsApproved(null, new BigDecimal("1000")))
                .expectError(InvalidCreditsDataException.class)
                .verify();
    }

    @Test
    void updateCreditsApproved_WithEmptyId_ShouldReturnInvalidCreditsDataException() {
        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.updateCreditsApproved("", new BigDecimal("1000")))
                .expectError(InvalidCreditsDataException.class)
                .verify();
    }

    @Test
    void updateCreditsApproved_WithNullAmount_ShouldReturnInvalidCreditsDataException() {
        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.updateCreditsApproved("test-id", null))
                .expectError(InvalidCreditsDataException.class)
                .verify();
    }

    @Test
    void updateCreditsApproved_WithZeroAmount_ShouldReturnInvalidCreditsDataException() {
        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.updateCreditsApproved("test-id", BigDecimal.ZERO))
                .expectError(InvalidCreditsDataException.class)
                .verify();
    }

    @Test
    void updateCreditsApproved_WithNegativeAmount_ShouldReturnInvalidCreditsDataException() {
        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.updateCreditsApproved("test-id", new BigDecimal("-100")))
                .expectError(InvalidCreditsDataException.class)
                .verify();
    }

    @Test
    void updateCreditsApproved_WhenRepositoryFails_ShouldReturnCreditsApprovedNotFoundException() {
        // Arrange
        String creditsApprovedId = "test-id";
        BigDecimal amountCreditApproved = new BigDecimal("1000");
        
        when(creditsApprovedRepository.updateCreditsApproved(anyString(), any(BigDecimal.class)))
                .thenReturn(Mono.error(new RuntimeException("Database error")));

        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.updateCreditsApproved(creditsApprovedId, amountCreditApproved))
                .expectError(CreditsApprovedNotFoundException.class)
                .verify();
    }

    @Test
    void getCreditsApproved_WithValidId_ShouldReturnCredits() {
        // Arrange
        String creditsApprovedId = "test-id";
        CreditsApproved expectedCredits = CreditsApproved.builder()
                .id(creditsApprovedId)
                .approvedCreditsCount(3L)
                .creditsAmount(new BigDecimal("3000.00"))
                .updatedAt(Instant.now())
                .build();

        when(creditsApprovedRepository.getCreditsApproved(creditsApprovedId))
                .thenReturn(Mono.just(expectedCredits));

        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.getCreditsApproved(creditsApprovedId))
                .expectNext(expectedCredits)
                .verifyComplete();
    }

    @Test
    void getCreditsApproved_WithNullId_ShouldReturnInvalidCreditsDataException() {
        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.getCreditsApproved(null))
                .expectError(InvalidCreditsDataException.class)
                .verify();
    }

    @Test
    void getCreditsApproved_WithEmptyId_ShouldReturnInvalidCreditsDataException() {
        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.getCreditsApproved(""))
                .expectError(InvalidCreditsDataException.class)
                .verify();
    }

    @Test
    void getCreditsApproved_WhenNotFound_ShouldReturnCreditsApprovedNotFoundException() {
        // Arrange
        String creditsApprovedId = "non-existent-id";
        
        when(creditsApprovedRepository.getCreditsApproved(creditsApprovedId))
                .thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.getCreditsApproved(creditsApprovedId))
                .expectError(CreditsApprovedNotFoundException.class)
                .verify();
    }

    @Test
    void getCreditsApproved_WhenRepositoryFails_ShouldReturnCreditsApprovedNotFoundException() {
        // Arrange
        String creditsApprovedId = "test-id";
        
        when(creditsApprovedRepository.getCreditsApproved(anyString()))
                .thenReturn(Mono.error(new RuntimeException("Database error")));

        // Act & Assert
        StepVerifier.create(creditsApprovedUseCase.getCreditsApproved(creditsApprovedId))
                .expectError(CreditsApprovedNotFoundException.class)
                .verify();
    }
}
