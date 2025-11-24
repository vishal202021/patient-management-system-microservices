package org.learner.billingservce1.repository;

import org.learner.billingservce1.model.BillingAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BillingRepo extends JpaRepository<BillingAccount,String> {

    Long countByStatus(String status);
}
