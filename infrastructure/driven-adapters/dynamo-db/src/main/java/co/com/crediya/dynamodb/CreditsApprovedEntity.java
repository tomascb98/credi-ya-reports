package co.com.crediya.dynamodb;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

import java.math.BigDecimal;
import java.time.Instant;

@DynamoDbBean
public class CreditsApprovedEntity {

    private String id;
    private Long approvedCreditsCount;
    private BigDecimal creditsAmount;
    private Instant updatedAt;

    public CreditsApprovedEntity() {
    }

    public CreditsApprovedEntity(String id, Long approvedCreditsCount, BigDecimal creditsAmount, Instant updatedAt) {
        this.id = id;
        this.approvedCreditsCount = approvedCreditsCount;
        this.creditsAmount = creditsAmount;
        this.updatedAt = updatedAt;
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id")
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @DynamoDbAttribute("approvedCreditsCount")
    public Long getApprovedCreditsCount() {
        return approvedCreditsCount;
    }

    public void setApprovedCreditsCount(Long approvedCreditsCount) {
        this.approvedCreditsCount = approvedCreditsCount;
    }

    @DynamoDbAttribute("creditsAmount")
    public BigDecimal getCreditsAmount() {
        return creditsAmount;
    }

    public void setCreditsAmount(BigDecimal creditsAmount) {
        this.creditsAmount = creditsAmount;
    }

    @DynamoDbAttribute("updatedAt")
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
