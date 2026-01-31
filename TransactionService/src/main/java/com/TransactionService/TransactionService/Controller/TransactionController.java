package com.TransactionService.TransactionService.Controller;


import com.TransactionService.TransactionService.Dto.ExecutePayment;
import com.TransactionService.TransactionService.Dto.UserPayment;
import com.TransactionService.TransactionService.TransactionService.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("transaction")
public class TransactionController {
    @Autowired
    TransactionService transactionService;

//    initiate payment
    @PostMapping("initiate")
    public ResponseEntity<String> initiateResponse(@RequestBody UserPayment user){
        transactionService.initiatePayment(user);
        return new ResponseEntity<String>("payment is initiated",HttpStatus.OK);
    }

//    execute payment
    @PostMapping("execute")
    public ResponseEntity<Boolean> executeResponse(@RequestBody ExecutePayment p){
        return new ResponseEntity<>(transactionService.executePayment(p),HttpStatus.OK);
    }
}
