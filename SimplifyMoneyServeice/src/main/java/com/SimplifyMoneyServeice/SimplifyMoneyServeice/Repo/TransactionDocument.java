package com.SimplifyMoneyServeice.SimplifyMoneyServeice.Repo;


import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto.PaymentMode;
import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "Payment")
public class TransactionDocument {
    @Id
    private String transactionId;

    private Integer userId;
    private PaymentMode paymentMode;
    private PaymentStatus status;
    private Double PurchaseValue;
    private Double GramOfGold;

}
