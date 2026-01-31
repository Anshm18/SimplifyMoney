package com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto;

import lombok.Data;

@Data
public class UserWrapper {
    private String transactionId;
    private PaymentMode paymentMode;
    private PaymentStatus status;
    private Double PurchaseValue;
    private Double GramOfGold;
}
