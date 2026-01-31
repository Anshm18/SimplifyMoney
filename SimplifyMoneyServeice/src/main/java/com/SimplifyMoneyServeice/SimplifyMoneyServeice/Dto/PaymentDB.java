package com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto;

import lombok.Data;

@Data
public class PaymentDB {
    private Integer userId;
    private String paymentMode;
    private Double PurchaseValue;
}
