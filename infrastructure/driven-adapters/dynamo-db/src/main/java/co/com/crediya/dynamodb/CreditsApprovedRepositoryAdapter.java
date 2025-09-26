package co.com.crediya.dynamodb;

import co.com.crediya.model.creditsapproved.CreditsApproved;
import co.com.crediya.model.creditsapproved.gateways.CreditsApprovedRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Repository
public class CreditsApprovedRepositoryAdapter implements CreditsApprovedRepository {

    private final DynamoDbAsyncClient ddb;
    private final String tableName;

    public CreditsApprovedRepositoryAdapter(
            DynamoDbAsyncClient ddb,
            @Value("${aws.dynamodb.TABLE_NAME}") String tableName
    ) {
        this.ddb = ddb;
        this.tableName = tableName;
    }

    @Override
    public Mono<CreditsApproved> updateCreditsApproved(String creditsApprovedId, BigDecimal amountCreditApproved) {
        // Operación atómica: suma contador y monto, actualiza timestamp
        UpdateItemRequest req = UpdateItemRequest.builder()
            .tableName(tableName)
            .key(Map.of("id", AttributeValue.builder().s(creditsApprovedId).build()))
            .updateExpression("ADD approvedCreditsCount :c, creditsAmount :a SET updatedAt = :now")
            .expressionAttributeValues(Map.of(
                ":c", AttributeValue.builder().n("1").build(),
                ":a", AttributeValue.builder().n(amountCreditApproved.toPlainString()).build(),
                ":now", AttributeValue.builder().s(Instant.now().toString()).build()
            ))
            .returnValues(ReturnValue.ALL_NEW) // devuelve el ítem actualizado
            .build();

        return Mono.fromFuture(ddb.updateItem(req))
            .map(resp -> {
                Map<String, AttributeValue> it = resp.attributes();
                return CreditsApproved.builder()
                        .id(it.get("id").s())
                        .approvedCreditsCount(Long.parseLong(it.getOrDefault("approvedCreditsCount", AttributeValue.builder().n("0").build()).n()))
                        .creditsAmount(new BigDecimal(it.getOrDefault("creditsAmount", AttributeValue.builder().n("0").build()).n()))
                        .updatedAt(Instant.parse(it.get("updatedAt").s()))
                        .build();
            });
    }

    @Override
    public Mono<CreditsApproved> getCreditsApproved(String creditsApprovedId) {
        GetItemRequest req = GetItemRequest.builder()
            .tableName(tableName)
            .key(Map.of("id", AttributeValue.builder().s(creditsApprovedId).build()))
            .build();

        return Mono.fromFuture(ddb.getItem(req))
            .flatMap(resp -> {
                if (!resp.hasItem() || resp.item().isEmpty()) return Mono.empty();
                Map<String, AttributeValue> it = resp.item();
                return Mono.just(CreditsApproved.builder()
                        .id(it.get("id").s())
                        .approvedCreditsCount(Long.parseLong(it.getOrDefault("approvedCreditsCount", AttributeValue.builder().n("0").build()).n()))
                        .creditsAmount(new BigDecimal(it.getOrDefault("creditsAmount", AttributeValue.builder().n("0").build()).n()))
                        .updatedAt(Instant.parse(it.get("updatedAt").s()))
                        .build());
            });
    }
}
