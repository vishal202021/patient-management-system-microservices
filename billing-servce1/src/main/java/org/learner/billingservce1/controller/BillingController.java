package org.learner.billingservce1.controller;
import org.learner.billingservce1.model.BillingAccount;
import org.learner.billingservce1.service.BillingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class BillingController {

    private final BillingService billingService;

    @Autowired
    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }



    @GetMapping("/billing")
    public ResponseEntity<List<BillingAccount>> getAllBillingAccounts(){
        List<BillingAccount> billingAccounts = billingService.getAllBillingAccounts();
        return ResponseEntity.ok().body(billingAccounts);
    }

    @GetMapping("/internal/status/{status}/count")
    public ResponseEntity<Long> getCountByStatus(@PathVariable String status){
        Long count=billingService.getCountByStatus(status);
        return ResponseEntity.ok().body(count);
    }

    @GetMapping("/internal/total/revenue")
    public ResponseEntity<Long> getTotalRevenue(){
        Long count=billingService.getTotalRevenue();
        return ResponseEntity.ok().body(count);
    }



}
