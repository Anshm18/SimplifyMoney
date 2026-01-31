package com.SimplifyMoneyServeice.SimplifyMoneyServeice.Feign;

import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto.ExecutePayment;
import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto.UserPayment;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient("TRANSACTIONSERVICE")
public interface Transaction {

    //    initiate payment
    @PostMapping("transaction/initiate")
    public ResponseEntity<String> initiateResponse(@RequestBody UserPayment user);

    //    execute payment
    @PostMapping("transaction/execute")
    public ResponseEntity<Boolean> executeResponse(@RequestBody ExecutePayment p);
}
