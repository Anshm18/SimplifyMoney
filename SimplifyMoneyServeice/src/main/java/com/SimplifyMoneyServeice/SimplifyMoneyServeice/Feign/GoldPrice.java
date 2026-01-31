package com.SimplifyMoneyServeice.SimplifyMoneyServeice.Feign;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient("PARTNERSERVICE")
public interface GoldPrice {
    @GetMapping("gold_price")
    public ResponseEntity<Integer> GetGoldPrice();
}
