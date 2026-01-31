package com.PartnerService.PartnerService.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class PartnerService {

    private static final Logger log = LoggerFactory.getLogger(PartnerService.class);

    public Integer getGoldPrice() {
        int max = 20000, min = 15000;
        int val = (int)(Math.random() * (max - min + 1)) + min;
        log.info("value of gold is {}",val);
        return val;
    }
}
