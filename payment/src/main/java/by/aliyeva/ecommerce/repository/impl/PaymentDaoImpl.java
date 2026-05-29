package by.aliyeva.ecommerce.repository.impl;

import static by.aliyeva.ecommerce.model.enums.PaymentStatus.SUCCESS;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;

import by.aliyeva.ecommerce.model.entity.Payment;
import by.aliyeva.ecommerce.model.enums.PaymentStatus;
import by.aliyeva.ecommerce.repository.PaymentDao;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.MatchOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PaymentDaoImpl implements PaymentDao {

  private final MongoTemplate mongoTemplate;

  @Override
  public Payment createPayment(Payment payment) {
    return mongoTemplate.save(payment);
  }

  @Override
  public List<Payment> getPaymentsByOrderId(String orderId) {
    Query query = new Query(Criteria.where("order_id").is(orderId));
    query.with(Sort.by(Direction.DESC, "timestamp"));
    return mongoTemplate.find(query, Payment.class);
  }

  @Override
  public List<Payment> getPaymentsByUserId(String userId){
    Query query = new Query(Criteria.where("user_id").is(userId));
    query.with(Sort.by(Direction.DESC, "timestamp"));
    return mongoTemplate.find(query, Payment.class);
  }

  @Override
  public List<Payment> getPaymentsByStatuses(List<PaymentStatus> statuses) {
    Query query = new Query(Criteria.where("status").in(statuses));
    query.with(Sort.by(Direction.DESC, "timestamp"));
    return mongoTemplate.find(query, Payment.class);
  }

  @Override
  public BigDecimal getTotalSumOfPaymentsForPeriod(LocalDateTime startDate, LocalDateTime endDate) {
    MatchOperation matchCompletedPayments = match(
        Criteria.where("timestamp").gte(startDate).lte(endDate)
            .and("status").is(SUCCESS)
    );

    Aggregation agg = newAggregation(
        matchCompletedPayments,
        group().sum("payment_amount").as("totalAmount")
    );

    AggregationResults<SumResult> results = mongoTemplate.aggregate(agg, "payments", SumResult.class);
    return Optional.ofNullable(results.getUniqueMappedResult())
        .map(SumResult::getTotalAmount)
        .orElse(BigDecimal.ZERO);
  }

  @Getter
  private static class SumResult {
    private BigDecimal totalAmount;
  }
}
