package org.learner.billingservce1.service;

import org.learner.billingservce1.model.BillingAccount;
import org.learner.billingservce1.repository.BillingRepo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BillingService {

    private final BillingRepo billingRepo;
    private final long FIXED_AMOUNT = 1500;

    public BillingService(BillingRepo billingRepo) {
        this.billingRepo = billingRepo;
    }
    public List<BillingAccount> getAllBillingAccounts() {
        return billingRepo.findAll();
    }

    public Long getCountByStatus(String status) {
        return billingRepo.countByStatus(status);
    }

    public Long getTotalRevenue() {
        Long activeCount=billingRepo.countByStatus("ACTIVE");
        if(activeCount==null||activeCount<0){
            return 0L;
        }
        return activeCount*FIXED_AMOUNT;
    }
}
