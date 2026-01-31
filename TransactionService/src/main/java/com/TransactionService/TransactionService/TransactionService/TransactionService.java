package com.TransactionService.TransactionService.TransactionService;


import com.TransactionService.TransactionService.Dto.ExecutePayment;
import com.TransactionService.TransactionService.Dto.UserPayment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Random;

@Slf4j
@Service
public class TransactionService {

    private final Random random = new Random();

    public void initiatePayment(UserPayment user) {
        int user_id = user.getUser_id();
        Double cost = user.getCost();
        String transaction_id = user.getTransaction_id();
        String paymentMode = user.getPaymentMode();

        log.info("Payment initiated: UserId={}, Cost={}, TransactionId={}, PaymentMode={}",
                user_id, cost, transaction_id, paymentMode);
    }

    public Boolean executePayment(ExecutePayment p) {
        log.info("Executed Payment of user id={}, transaction_id={}",p.getUserId(),p.getTransactionId());

        boolean s = random.nextBoolean();
        if(s) return Boolean.TRUE;
        return Boolean.FALSE;
    }
}
