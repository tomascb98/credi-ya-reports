package co.com.crediya.sqs.listener.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditApprovedMessage {
    
    // Solo lo que realmente necesitamos
    private String resultado;
    private BigDecimal monto;
}
