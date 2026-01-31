package com.TransactionService.TransactionService.Dto;

import lombok.Data;

@Data
public class UserPayment {
    private int user_id;
    private Double cost;
    private String transaction_id;
    private String paymentMode;
}
