package com.TransactionService.TransactionService.Dto;

import lombok.Data;

@Data
public class ExecutePayment {
    private int userId;
    private String transactionId;
}
