package co.com.crediya.sqs.listener;

import co.com.crediya.sqs.listener.model.CreditApprovedMessage;
import co.com.crediya.usecase.creditsapproved.CreditsApprovedUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.sqs.model.Message;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class SQSProcessor implements Function<Message, Mono<Void>> {
    
    private final CreditsApprovedUseCase creditsApprovedUseCase;

    @Override
    public Mono<Void> apply(Message message) {
        log.info("=== MENSAJE RECIBIDO DE CREDIT-DECISIONS ===");
        log.info("Message ID: {}", message.messageId());
        log.info("Message Body: {}", message.body());
        log.info("=== PROCESANDO DECISIÓN ===");
        
        return Mono.fromCallable(() -> mapCreditDecision(message.body()))
                .flatMap(this::processCreditApproved)
                .doOnSuccess(v -> log.info("Decisión procesada exitosamente"))
                .doOnError(e -> log.error("Error procesando decisión: {}", e.getMessage()))
                .onErrorResume(IllegalArgumentException.class, e -> {
                    log.error("Error de validación en mensaje: {}", e.getMessage());
                    return Mono.empty(); // Continuar procesando otros mensajes
                })
                .onErrorResume(Exception.class, e -> {
                    log.error("Error inesperado procesando decisión: {}", e.getMessage());
                    return Mono.empty(); // Continuar procesando otros mensajes
                })
                .then();
    }
    
    private CreditApprovedMessage mapCreditDecision(String messageBody) {
        if (messageBody == null || messageBody.isBlank()) {
            throw new IllegalArgumentException("Mensaje vacío o nulo");
        }

        log.info("🔍 DEBUG - Parsing mensaje:");
        log.info("📝 Message body: {}", messageBody);

        // El mensaje es de SNS, necesitamos extraer el JSON del campo "Message"
        String actualJson = extractSNSMessage(messageBody);
        log.info("📦 DEBUG - JSON extraído de SNS:");
        log.info("📝 Actual JSON: {}", actualJson);

        // Solo extraer lo que realmente necesitamos
        String decision = extractValue(actualJson, "resultado");
        BigDecimal amount = extractAmount(actualJson);
        
        log.info("🎯 DEBUG - Valores extraídos:");
        log.info("📊 resultado: '{}'", decision);
        log.info("💰 monto: {}", amount);

        return CreditApprovedMessage.builder()
                .resultado(decision)
                .monto(amount)
                .build();
    }
    
    private String extractSNSMessage(String snsMessage) {
        // Extraer el JSON del campo "Message" del mensaje SNS
        // Usar un patrón más robusto que capture todo el JSON hasta el final
        String pattern = "\"Message\"\\s*:\\s*\"(.*?)\"\\s*,\\s*\"Timestamp\"";
        Pattern p = Pattern.compile(pattern, Pattern.DOTALL);
        java.util.regex.Matcher m = p.matcher(snsMessage);
        if (m.find()) {
            String jsonMessage = m.group(1);
            // Decodificar caracteres escapados
            jsonMessage = jsonMessage.replace("\\\"", "\"")
                                   .replace("\\\\", "\\")
                                   .replace("\\n", "\n")
                                   .replace("\\r", "\r")
                                   .replace("\\t", "\t");
            log.info("✅ JSON extraído correctamente del mensaje SNS");
            return jsonMessage;
        }
        
        log.error("❌ No se pudo extraer el JSON del mensaje SNS");
        throw new IllegalArgumentException("No se pudo extraer el JSON del mensaje SNS");
    }
    
    private String extractValue(String json, String... fieldNames) {
        for (String field : fieldNames) {
            // Buscar tanto valores con comillas como sin comillas
            String pattern = "\"" + field + "\"\\s*:\\s*\"([^\"]+)\"";
            Pattern p = Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(json);
            if (m.find()) {
                return m.group(1);
            }
            
            // También buscar valores sin comillas (números, booleanos)
            String patternNoQuotes = "\"" + field + "\"\\s*:\\s*([^,}]+)";
            Pattern p2 = Pattern.compile(patternNoQuotes);
            java.util.regex.Matcher m2 = p2.matcher(json);
            if (m2.find()) {
                return m2.group(1).trim();
            }
        }
        return null;
    }
    
    private BigDecimal extractAmount(String json) {
        // Buscar el campo montoPrestamo que es el monto total del préstamo (capital puro)
        String pattern = "\"montoPrestamo\"\\s*:\\s*([0-9.]+)";
        Pattern p = Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        if (m.find()) {
            try {
                log.info("Found montoPrestamo: {}", m.group(1));
                return new BigDecimal(m.group(1));
            } catch (NumberFormatException e) {
                log.warn("Error parsing montoPrestamo: {}", m.group(1));
            }
        }
        
        // Fallback: buscar cuotaPrestamoNuevo (por compatibilidad)
        String fallbackPattern = "\"cuotaPrestamoNuevo\"\\s*:\\s*([0-9.]+)";
        Pattern fallbackP = Pattern.compile(fallbackPattern);
        java.util.regex.Matcher fallbackM = fallbackP.matcher(json);
        if (fallbackM.find()) {
            try {
                log.info("Using cuotaPrestamoNuevo as fallback: {}", fallbackM.group(1));
                return new BigDecimal(fallbackM.group(1));
            } catch (NumberFormatException e) {
                log.warn("Error parsing cuotaPrestamoNuevo: {}", fallbackM.group(1));
            }
        }
        
        log.warn("No amount found in message, using default 0");
        return BigDecimal.ZERO; // Valor por defecto
    }
    
    private Mono<Void> processCreditApproved(CreditApprovedMessage creditMessage) {
        log.info("Processing credit decision: resultado={}, monto={}", 
                creditMessage.getResultado(), creditMessage.getMonto());
        
        // Solo procesar si el crédito está aprobado
        String resultado = creditMessage.getResultado();
        if (resultado == null || !"APROBADO".equalsIgnoreCase(resultado)) {
            log.info("Credit not approved, skipping: resultado={}", resultado);
            return Mono.empty();
        }
        
        // Usar ID fijo para el contador global de créditos aprobados
        String creditsApprovedId = "global-credits-counter";
        BigDecimal monto = creditMessage.getMonto() != null ? creditMessage.getMonto() : BigDecimal.ZERO;
        
        return creditsApprovedUseCase.updateCreditsApproved(creditsApprovedId, monto)
                .doOnSuccess(result -> log.info("Credits approved updated successfully: totalCount={}, totalAmount={}", 
                        result.getApprovedCreditsCount(), result.getCreditsAmount()))
                .then();
    }
}
