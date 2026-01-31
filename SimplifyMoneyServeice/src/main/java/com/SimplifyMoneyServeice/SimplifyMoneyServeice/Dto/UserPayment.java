package com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserPayment {
    private int userId;
    private Double cost;
    private String transactionId;
    private String paymentMode;
}
