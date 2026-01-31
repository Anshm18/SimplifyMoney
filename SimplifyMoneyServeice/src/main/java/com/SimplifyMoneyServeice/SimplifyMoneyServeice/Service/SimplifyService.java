package com.SimplifyMoneyServeice.SimplifyMoneyServeice.Service;

import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Dto.*;
import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Feign.GoldPrice;
import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Feign.Transaction;
import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Repo.TransactionDB;
import com.SimplifyMoneyServeice.SimplifyMoneyServeice.Repo.TransactionDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SimplifyService {

    private static final Logger log = LoggerFactory.getLogger(SimplifyService.class);
    @Autowired
    TransactionDB trans;

    @Autowired
    GoldPrice priceGold;

    @Autowired
    Transaction payment;

    public ResponseEntity<String> createTransaction(PaymentDB p) {
        try{
            String uuid = UUID.randomUUID().toString();
            String _id = uuid.substring(0, 10);
            ResponseEntity<Integer> goldResponse = priceGold.GetGoldPrice();
            double gramOfGold;

            if (goldResponse == null || goldResponse.getBody() == null || p.getPurchaseValue() == null || p.getPurchaseValue() == 0) {
                gramOfGold = 0.0;
            } else {
                Integer priceOfGold = goldResponse.getBody();
                gramOfGold = p.getPurchaseValue() / priceOfGold.doubleValue(); // money / price per gram
            }



            TransactionDocument doc = new TransactionDocument();
            doc.setTransactionId(_id);
            doc.setUserId(p.getUserId());
            doc.setStatus(PaymentStatus.PENDING);
            doc.setPurchaseValue(p.getPurchaseValue());
            doc.setGramOfGold(gramOfGold);

            String mode = p.getPaymentMode();
            if(mode == null){
                return new ResponseEntity<>("Payment mode cannot be null", HttpStatus.BAD_REQUEST);
            }
            switch (mode.toLowerCase()){
                case "upi":
                    doc.setPaymentMode(PaymentMode.UPI);
                    break;
                case "card":
                    doc.setPaymentMode(PaymentMode.CARD);
                    break;
                case "net-banking":
                    doc.setPaymentMode(PaymentMode.NETBANKING);
                    break;
                default:
                    return new ResponseEntity<>("Inappropriate Payment mode",HttpStatus.BAD_REQUEST);
            }

            UserPayment initPay = new UserPayment();
            initPay.setTransactionId(_id);
            initPay.setUserId(p.getUserId());
            initPay.setCost(p.getPurchaseValue());
            payment.initiateResponse(initPay);

            trans.save(doc);


            return new ResponseEntity<>(_id,HttpStatus.CREATED);
        } catch (Exception e) {
            log.info(e.getMessage());
            return new ResponseEntity<>("Server Error",HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public ResponseEntity<String> executeTransaction(ExecutePayment t) {
        try{
            Optional<TransactionDocument> optionalTx = trans.findByTransactionIdAndUserId(t.getTransactionId(), t.getUserId());
            if(optionalTx.isEmpty()) {
                return new ResponseEntity<>("Transaction not found", HttpStatus.NOT_FOUND);
            }
            Boolean isSuccess = payment.executeResponse(t).getBody();
            if(isSuccess == null) return new ResponseEntity<>("Bad Request",HttpStatus.BAD_REQUEST);
            TransactionDocument tx = optionalTx.get();
            // set status SUCCESS or FAILED
            tx.setStatus(isSuccess ? PaymentStatus.SUCCESSFUL : PaymentStatus.FAILURE);
            trans.save(tx);
            return new ResponseEntity<>("Payment is executed successfully",HttpStatus.OK);
        } catch (Exception e) {
            log.info(e.getMessage());
            return new ResponseEntity<>("Server Error",HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public ResponseEntity<List<UserWrapper>> getAllUsers() {
        try{
            List<TransactionDocument> l = trans.findAll();
            List<UserWrapper> newl = new ArrayList<>();
            for(TransactionDocument t: l){
                UserWrapper temp = new UserWrapper();
                temp.setStatus(t.getStatus());
                temp.setPaymentMode(t.getPaymentMode());
                temp.setTransactionId(t.getTransactionId());
                temp.setGramOfGold(t.getGramOfGold());
                temp.setPurchaseValue(t.getPurchaseValue());
                newl.add(temp);
            }
            return new ResponseEntity<>(newl,HttpStatus.OK);
        } catch (Exception e) {
            log.info(e.getMessage());
            List<UserWrapper> l = new ArrayList<>();
            return new ResponseEntity<>(l,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public ResponseEntity<List<UserWrapper>> getAllUsersById(Integer userId) {
        try{
            ArrayList<TransactionDocument> l = trans.findByUserId(userId);
            List<UserWrapper> newl = new ArrayList<>();
            for(TransactionDocument t: l){
                UserWrapper temp = new UserWrapper();
                temp.setStatus(t.getStatus());
                temp.setPaymentMode(t.getPaymentMode());
                temp.setTransactionId(t.getTransactionId());
                temp.setGramOfGold(t.getGramOfGold());
                temp.setPurchaseValue(t.getPurchaseValue());
                newl.add(temp);
            }
            return new ResponseEntity<>(newl,HttpStatus.OK);
        } catch (Exception e) {
            log.info(e.getMessage());
            List<UserWrapper> l = new ArrayList<>();
            return new ResponseEntity<>(l,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
