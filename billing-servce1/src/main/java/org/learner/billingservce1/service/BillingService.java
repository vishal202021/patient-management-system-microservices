package org.learner.billingservce1.service;

import org.learner.billingservce1.model.BillingAccount;
import org.learner.billingservce1.repository.BillingRepo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BillingService {

    private final BillingRepo billingRepo;
    public BillingService(BillingRepo billingRepo) {
        this.billingRepo = billingRepo;
    }
    public List<BillingAccount> getAllBillingAccounts() {
        return billingRepo.findAll();
    }
}
