package org.learner.billingservce1.grpc;

import billing.BillingResponse;
import billing.BillingServiceGrpc.BillingServiceImplBase;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.learner.billingservce1.model.BillingAccount;
import org.learner.billingservce1.repository.BillingRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@GrpcService
public class BillingGrpcService extends BillingServiceImplBase {
    private static final Logger log = LoggerFactory.getLogger(BillingGrpcService.class);

    private final BillingRepo billingRepo;

    BillingGrpcService(BillingRepo billingRepo) {
        this.billingRepo = billingRepo;
    }


    @Override
    public void createBillingAccount(billing.BillingRequest billingRequest,
                                     StreamObserver<billing.BillingResponse> responseObserver){
        log.info("createBillingAccount request recieved {}",billingRequest.toString());
        String accountId="ACC-"+System.currentTimeMillis();
        BillingAccount account = BillingAccount.builder()
                .accountId(accountId)
                .patientId(billingRequest.getPatientId())
                .patientName(billingRequest.getName())
                .patientEmail(billingRequest.getEmail())
                .patientBalance(1500.0)
                .status("ACTIVE")
                .createdAt(java.time.LocalDateTime.now().toString())
                .build();

        billingRepo.save(account);


        BillingResponse billingResponse = BillingResponse.newBuilder()
                .setAccountId(accountId)
                .setStatus("ACTIVE")
                .build();

        responseObserver.onNext(billingResponse);
        responseObserver.onCompleted();
    }
}
