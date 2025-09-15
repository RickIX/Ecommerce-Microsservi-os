package com.tcc.microsservicos.paymentservice.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class OrderDTO {
    private Long id;
    private String status;
    private BigDecimal totalAmount;
}