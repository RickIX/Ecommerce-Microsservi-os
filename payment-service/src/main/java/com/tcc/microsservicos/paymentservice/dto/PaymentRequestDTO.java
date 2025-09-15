package com.tcc.microsservicos.paymentservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentRequestDTO {
    private String paymentMethod; // Ex: "CREDIT_CARD_SIMULATED", "PIX_SIMULATED"
}