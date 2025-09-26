package co.com.crediya.model.creditsapproved;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
//import lombok.NoArgsConstructor;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CreditsApproved {
    private String id;
    private Long approvedCreditsCount;
    private BigDecimal creditsAmount;
    private Instant updatedAt;
}
