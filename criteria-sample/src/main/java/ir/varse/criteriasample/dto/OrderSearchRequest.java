package ir.varse.criteriasample.dto;

import ir.varse.criteriasample.entity.OrderStatus;
import ir.varse.search.CompareType;
import ir.varse.search.SpecificationField;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderSearchRequest {

    @SpecificationField(path = "customer.firstName", compareType = CompareType.LIKE)
    private String customerName;

    @SpecificationField(path = "customer.city", compareType = CompareType.LIKE)
    private String customerCity;

    @SpecificationField(path = "status", compareType = CompareType.EQUAL)
    private OrderStatus status;

    @SpecificationField(path = "amount", compareType = CompareType.GREATER_THAN_EQUAL)
    private BigDecimal minAmount;

    @SpecificationField(path = "amount", compareType = CompareType.LESS_THAN_EQUAL)
    private BigDecimal maxAmount;

    @SpecificationField(path = "createdAt", compareType = CompareType.GREATER_THAN_EQUAL)
    private LocalDateTime createdAtFrom;

    @SpecificationField(path = "createdAt", compareType = CompareType.LESS_THAN_EQUAL)
    private LocalDateTime createdAtTo;

    private Integer page;

    private Integer size;

    private String sortBy;

    private String sortDirection;
}