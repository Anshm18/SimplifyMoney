package com.SimplifyMoneyServeice.SimplifyMoneyServeice.Controller;

import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto.ExecutePayment;
import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto.PaymentDB;
import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto.UserWrapper;
import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Service.SimplifyService;
import org.apache.http.protocol.HTTP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api")
public class SimplifyController {
    @Autowired
    SimplifyService simplifyService;

    @PostMapping("createTransaction")
    public ResponseEntity<String> createTransaction(@RequestBody PaymentDB p){
        return simplifyService.createTransaction(p);
    }

    @PostMapping("executeTransaction")
    public ResponseEntity<String> executeTransaction(@RequestBody ExecutePayment Transaction){
        return simplifyService.executeTransaction(Transaction);
    }

    @GetMapping("getAllUsers")
    public ResponseEntity<List<UserWrapper>> getAllUsers(){
        return simplifyService.getAllUsers();
    }

    @GetMapping("getUser/{userId}")
    public ResponseEntity<List<UserWrapper>> getUserById(@PathVariable Integer userId){
        return simplifyService.getAllUsersById(userId);
    }
}
