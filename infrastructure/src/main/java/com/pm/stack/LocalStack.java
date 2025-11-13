package com.pm.stack;

import software.amazon.awscdk.*;
import software.amazon.awscdk.services.ec2.*;
import software.amazon.awscdk.services.ec2.InstanceType;
import software.amazon.awscdk.services.ecs.*;
import software.amazon.awscdk.services.ecs.Protocol;
import software.amazon.awscdk.services.ecs.patterns.ApplicationLoadBalancedFargateService;
import software.amazon.awscdk.services.logs.LogGroup;
import software.amazon.awscdk.services.logs.RetentionDays;
import software.amazon.awscdk.services.msk.CfnCluster;
import software.amazon.awscdk.services.rds.*;
import software.amazon.awscdk.services.route53.CfnHealthCheck;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class LocalStack extends Stack {

    private final Vpc vpc;
    private final Cluster ecsCluster;


    public LocalStack(final App scope,final String id, final StackProps props){
        super(scope,id,props);

        this.vpc=createVpc();

        DatabaseInstance authServiceDb=createDatabase("AuthServiceDb","auth-service-db");
        DatabaseInstance patientServiceDb=createDatabase("PatientServiceDb","patient-service-db");
        DatabaseInstance billingServiceDb=createDatabase("BillingServiceDb","billing-service-db");
        DatabaseInstance notificationServiceDb=createDatabase("NotificationServiceDb","notification-service-db");
        DatabaseInstance appointmentServiceDb=createDatabase("AppointmentServiceDb","appointment-service-db");
        DatabaseInstance doctorServiceDb=createDatabase("DoctorServiceDb","doctor-service-db");
        DatabaseInstance analyticServiceDb=createDatabase("AnalyticServiceDb","analytics-service-db");
        CfnHealthCheck authDbHealthCheck=createDbHealthCheck(authServiceDb,"AuthServiceDbHealthCheck");
        CfnHealthCheck patientDbHealthCheck=createDbHealthCheck(patientServiceDb,"PatientServiceDbHealthCheck");
        CfnHealthCheck billingDbHealthCheck=createDbHealthCheck(billingServiceDb,"BillingServiceDbHealthCheck");
        CfnHealthCheck notificationDbHealthCheck=createDbHealthCheck(notificationServiceDb,"NotificationServiceDbHealthCheck");
        CfnHealthCheck appointmentDbHealthCheck=createDbHealthCheck(appointmentServiceDb,"AppointmentServiceDbHealthCheck");
        CfnHealthCheck doctorDbHealthCheck=createDbHealthCheck(doctorServiceDb,"DoctorServiceDbHealthCheck");
        CfnHealthCheck analyticDbHealthCheck=createDbHealthCheck(analyticServiceDb,"AnalyticServiceDbHealthCheck");
        CfnCluster mskCluster=createMskCluster();
        this.ecsCluster=createEcsCluster();
        FargateService authService=
                createFargateService("AuthService",
                        "auth-service",
                        List.of(4005),
                        authServiceDb,
                        Map.of("JWT_SECRET","YjlmNmM4ZTBiMmQ3YTRmMTk3ZTBmOThjZGExNGE2MmI0YTU1ZThjOTM5ZDRjMWVmOTM3YTZiZTcyZTgxZjRlMQ=="));
         authService.getNode().addDependency(authDbHealthCheck);
         authService.getNode().addDependency(authServiceDb);

         FargateService billingService=
                 createFargateService("BillingService",
                         "billing-servce1",
                         List.of(4001,9001),
                         billingServiceDb,
                         null);
         billingService.getNode().addDependency(billingDbHealthCheck);
         billingService.getNode().addDependency(billingServiceDb);

         FargateService analyticService=
                 createFargateService("AnalyticService",
                         "analystics-service",
                         List.of(4002),
                         analyticServiceDb,
                         null);
         analyticService.getNode().addDependency(mskCluster);
         analyticService.getNode().addDependency(analyticDbHealthCheck);
         analyticService.getNode().addDependency(analyticServiceDb);

         FargateService patientService=
                 createFargateService("PatientService",
                         "patient-service",
                         List.of(4000),
                         patientServiceDb,
                         Map.of(
                                "BILLING_SERVICE_ADDRESS","host.docker.internal",
                                "BILLING_SERVICE_GRPC_PORT","9001"
                         ));
         patientService.getNode().addDependency(patientDbHealthCheck);
         patientService.getNode().addDependency(patientServiceDb);
         patientService.getNode().addDependency(billingService);
         patientService.getNode().addDependency(mskCluster);

         FargateService notificationService=
                 createFargateService("NotificationService",
                         "notification-service",
                         List.of(4006),
                         notificationServiceDb,
                         Map.of(
                             "SPRING_MAIL_HOST","smtp.gmail.com",
                             "SPRING_MAIL_PORT","587",
                             "SPRING_MAIL_USERNAME","vishaljadhav55429@gmail.com",
                             "SPRING_MAIL_PASSWORD","alzxuhcyjtizeger",
                                 "SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH", "true",
                                 "SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE", "true",
                                 "SPRING_MAIL_PROPERTIES_MAIL_DEBUG", "true"
                                 ));
        notificationService.getNode().addDependency(notificationDbHealthCheck);
        notificationService.getNode().addDependency(notificationServiceDb);
        notificationService.getNode().addDependency(mskCluster);

        FargateService appointmentService=
                createFargateService("AppointmentService",
                        "appointment-service",
                        List.of(4008),
                        appointmentServiceDb,
                        null);
        appointmentService.getNode().addDependency(appointmentDbHealthCheck);
        appointmentService.getNode().addDependency(appointmentServiceDb);
        appointmentService.getNode().addDependency(mskCluster);

        FargateService doctorService=
                createFargateService("DoctorService",
                        "doctor-service",
                        List.of(4007),
                        doctorServiceDb,
                        null);
        doctorService.getNode().addDependency(doctorDbHealthCheck);
        doctorService.getNode().addDependency(doctorServiceDb);

       createApiGatewayService();


    }

    private Vpc createVpc(){
        return Vpc.Builder.create(this,"PatientManagementVPC")
                .vpcName("PatientManagementVPC")
                .maxAzs(1)
                .natGateways(0)
                .build();
    }

    private DatabaseInstance createDatabase(String id,String dbname){
        return DatabaseInstance.Builder.create(this,id)
                .engine(DatabaseInstanceEngine.postgres(PostgresInstanceEngineProps.builder()
                        .version(PostgresEngineVersion.VER_15_4)
                        .build()))
                .vpc(vpc)
                .vpcSubnets(SubnetSelection.builder()
                        .subnets(List.of(vpc.getPublicSubnets().get(0)))
                        .build())

                .instanceType(InstanceType.of(InstanceClass.BURSTABLE2, InstanceSize.MICRO))
                .allocatedStorage(20)
                .credentials(Credentials.fromGeneratedSecret("admin_user"))
                .databaseName(dbname)
                .removalPolicy(RemovalPolicy.DESTROY)
                .build();
    }

    private CfnHealthCheck createDbHealthCheck(DatabaseInstance db,String id){
        return CfnHealthCheck.Builder.create(this,id)
                .healthCheckConfig(CfnHealthCheck.HealthCheckConfigProperty.builder()
                        .type("TCP")
                        .port(Token.asNumber(db.getDbInstanceEndpointPort()))
                        .ipAddress(db.getDbInstanceEndpointAddress())
                        .requestInterval(30)
                        .failureThreshold(3)
                        .build())
                .build();
    }

    private CfnCluster createMskCluster(){
        return CfnCluster.Builder.create(this,"MskCluster")
                .clusterName("kafka-cluster")
                .kafkaVersion("3.8.x")
                .numberOfBrokerNodes(1)
                .brokerNodeGroupInfo(CfnCluster.BrokerNodeGroupInfoProperty.builder()
                        .instanceType("kafka.t3.small")
                        .clientSubnets(vpc.getPrivateSubnets()
                                .stream().map(ISubnet::getSubnetId)
                                .collect(Collectors.toList()))
                        .brokerAzDistribution("DEFAULT").build()).build();
    }

    private Cluster createEcsCluster(){
        return Cluster.Builder.create(this,"PatientManagementCluster")
                .vpc(vpc)
                .defaultCloudMapNamespace(CloudMapNamespaceOptions.builder()
                        .name("patient-management.local")
                        .build())
                .build();
    }

    private FargateService createFargateService(String id,
                                                String imageName,
                                                List<Integer> ports,
                                                DatabaseInstance db,
                                                Map<String,String> additionalEnvVars){
        FargateTaskDefinition taskDefinition=FargateTaskDefinition.Builder
                .create(this,id + "Task")
                .cpu(256)
                .memoryLimitMiB(512)
                .build();

        ContainerDefinitionOptions.Builder containerDefinitionOptions=ContainerDefinitionOptions.builder()
                .image(ContainerImage.fromRegistry(imageName))
                .portMappings(ports.stream()
                        .map(port->PortMapping.builder()
                                .containerPort(port)
                                .hostPort(port)
                                .protocol(Protocol.TCP)
                                .build())
                        .toList()
                )
                .logging(LogDriver.awsLogs(AwsLogDriverProps.builder()
                                .logGroup(LogGroup.Builder.create(this,id + "LogGroup")
                                        .logGroupName("/ecs/" +imageName)
                                        .removalPolicy(RemovalPolicy.DESTROY)
                                        .retention(RetentionDays.ONE_DAY)
                                        .build())
                                .streamPrefix(imageName)
                        .build()));

        Map<String,String> envVars=new HashMap<>();
        envVars.put("SPRING_KAFKA_BOOTSTRAP_SERVERS","localhost.localstack.cloud:4510, localhost.localstack.cloud:4511, localhost.localstack.cloud:4512");

        if(additionalEnvVars!=null){
            envVars.putAll(additionalEnvVars);
        }

        if(db!=null){
            envVars.put("SPRING_DATASOURCE_URL","jdbc:postgresql://%s:%s/%s-db".formatted(
                    db.getDbInstanceEndpointAddress(),
                    db.getDbInstanceEndpointPort(),
                    imageName
            ));
            envVars.put("SPRING_DATASOURCE_USERNAME","admin_user");
            envVars.put("SPRING_DATASOURCE_PASSWORD",
                    db.getSecret().secretValueFromJson("password").toString());
            envVars.put("SPRING_JPA_HIBERNATE_DDL_AUTO","update");
            envVars.put("SPRING_SQL_INIT_MODE","always");
            envVars.put("SPRING_JPA_PROPERTIES_HIBERNATE_DIALECT", "org.hibernate.dialect.PostgreSQLDialect");
            envVars.put("SPRING_DATASOURCE_HIKARI_INITIALIZATION_FAIL_TIMEOUT","60000");
        }

        containerDefinitionOptions.environment(envVars);
        taskDefinition.addContainer(imageName + "Container",containerDefinitionOptions.build());

        return FargateService.Builder.create(this,id)
                .cluster(ecsCluster)
                .taskDefinition(taskDefinition)
                .assignPublicIp(false)
                .serviceName(imageName)
                .build();

    }

    private void createApiGatewayService(){
        FargateTaskDefinition taskDefinition=FargateTaskDefinition.Builder
                .create(this, "ApiGateWayTaskDefinition")
                .cpu(256)
                .memoryLimitMiB(512)
                .build();

        ContainerDefinitionOptions containerDefinitionOptions=ContainerDefinitionOptions.builder()
                .image(ContainerImage.fromRegistry("api-gateway"))
                .environment(Map.of(
                        "SPRING_PROFILES_ACTIVE","prod",
                        "AUTH_SERVICE_URL","http://host.docker.internal:4005"
                ))
                .portMappings(List.of(4004).stream()
                        .map(port->PortMapping.builder()
                                .containerPort(port)
                                .hostPort(port)
                                .protocol(Protocol.TCP)
                                .build())
                        .toList()
                )
                .logging(LogDriver.awsLogs(AwsLogDriverProps.builder()
                        .logGroup(LogGroup.Builder.create(this, "ApiGatewayLogGroup")
                                .logGroupName("/ecs/api-gateway")
                                .removalPolicy(RemovalPolicy.DESTROY)
                                .retention(RetentionDays.ONE_DAY)
                                .build())
                        .streamPrefix("api-gateway")
                        .build()))
                .build();
        taskDefinition.addContainer("APIGatewayContainer",containerDefinitionOptions);
        ApplicationLoadBalancedFargateService apiGateway=
                ApplicationLoadBalancedFargateService.Builder
                        .create(this,"ApiGatewayService")
                        .cluster(ecsCluster)
                        .serviceName("api-gateway")
                        .taskDefinition(taskDefinition)
                        .desiredCount(1)
                        .healthCheckGracePeriod(Duration.seconds(60))
                        .build();

    }

    public static void main(final String[] args) {
        App app = new App(AppProps.builder().outdir("./cdk.out").build());
        StackProps props = StackProps.builder()
                .synthesizer(new BootstraplessSynthesizer())
                .build();
        new LocalStack(app,"localstack",props);
        app.synth();
        System.out.println("App synthesizing in progress...");
    }

}
