package org.learner.aiservices.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.learner.aiservices.model.AiModel;
import org.learner.aiservices.repo.AiServiceRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.*;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class AiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.url}")
    private String geminiUrl;

    private final AiServiceRepo repo;
    private final StringRedisTemplate redisTemplate;
    private final WebClient webClient;

    @Autowired
    public AiService(AiServiceRepo repo, StringRedisTemplate redisTemplate,WebClient webClient) {
        this.repo = repo;
        this.redisTemplate = redisTemplate;
        this.webClient = webClient;
    }

    public Long getTodayCount() {
        return callEndpoint("http://api-gateway:4004/patients/internal/today/count");
    }

    public Long getMonthlyCount() {
        return callEndpoint("http://api-gateway:4004/patients/internal/month/count");
    }

    public Long getTodayAppointments() {
        return callEndpoint("http://api-gateway:4004/appointment/internal/today/count");
    }

    public Long getMonthlyAppointments() {
        return callEndpoint("http://api-gateway:4004/appointment/internal/month/count");
    }

    public Long getTodayAppointmentsByStatus(String status) {
        return callEndpoint("http://api-gateway:4004/appointment/internal/status/" + status + "/count");
    }

    public Long getActiveBillsCount() {
        return callEndpoint("http://api-gateway:4004/billing/internal/status/ACTIVE/count");
    }

    public Long getTotalRevenue() {
        return callEndpoint("http://api-gateway:4004/billing/internal/total/revenue");
    }

    private String extractStatus(String message) {
        message = message.toLowerCase();
        String[] statuses = {"active", "pending", "cancelled", "completed"};

        for (String s : statuses) {
            if (message.contains(s)) {
                return s;
            }
        }

        return null;
    }

    private Long callEndpoint(String url){
        try{
            String response=webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            if (response == null || response.isEmpty()) {
                return -1L;
            }
            return Long.parseLong(response.trim());
        }catch (Exception e){
            System.out.println("Error calling endpoint: " + e.getMessage());
            return -1L;
        }
    }


    public String chat(String sessionId,String userMessage) {

        try {
            String normalized = userMessage.toLowerCase().replaceAll("[^a-z0-9 ]", "").trim();

            boolean isBusinessQuery =
                    normalized.contains("patient") ||
                            normalized.contains("patients") ||
                            normalized.contains("appointment") ||
                            normalized.contains("billing") ||
                            normalized.contains("month")||
                            normalized.contains("appointments")||
                            normalized.contains("active")||
                            normalized.contains("bill") ||
                            normalized.contains("status") ||
                            normalized.contains("revenue");


            if (!isBusinessQuery) {
                String cacheResponse = redisTemplate.opsForValue().get(userMessage.trim());
                if (cacheResponse != null) {
                    saveMessage(sessionId, "ai", cacheResponse);
                    return cacheResponse;
                }
            }

            if (normalized.toLowerCase().contains("patients") &&
                    normalized.toLowerCase().contains("today")) {

                Long count = getTodayCount();
                String reply = (count >= 0)
                        ? "You have " + count + " patients today."
                        : "Unable to fetch today's patient count.";

                saveMessage(sessionId, "ai", reply);
                return reply;
            }


            if (normalized.toLowerCase().contains("patients") &&
                    normalized.toLowerCase().contains("month")){
                Long count=getMonthlyCount();
                String reply=(count>=0)?
                        "You have " + count + " patients this month."
                        : "Unable to fetch monthly patient count.";
                saveMessage(sessionId,"ai",reply);
                return reply;
            }

            if (normalized.contains("appointments") && normalized.contains("today")) {
                Long count = getTodayAppointments();
                String reply = (count >= 0)
                        ? "You have " + count + " appointments today."
                        : "Unable to fetch today's appointment count.";

                saveMessage(sessionId, "ai", reply);
                return reply;
            }

            if (normalized.contains("appointments") && normalized.contains("month")) {
                Long count = getMonthlyAppointments();
                String reply = (count >= 0)
                        ? "You have " + count + " appointments this month."
                        : "Unable to fetch monthly appointment count.";

                saveMessage(sessionId, "ai", reply);
                return reply;
            }


            if (normalized.contains("appointments") && normalized.contains("status")) {

                String status = extractStatus(normalized);
                if (status != null) {

                    Long count = getTodayAppointmentsByStatus(status);
                    String reply = (count >= 0)
                            ? "You have " + count + " appointments with status '" + status + "'."
                            : "Unable to fetch appointment count for status '" + status + "'.";

                    saveMessage(sessionId, "ai", reply);
                    return reply;
                }
            }

            if (normalized.contains("active bills") || normalized.contains("billing active account")) {
                Long count = getActiveBillsCount();

                String reply = (count >= 0)
                        ? "There are " + count + " active bills in the system."
                        : "Unable to fetch active billing records.";

                saveMessage(sessionId, "ai", reply);
                return reply;
            }


            if (normalized.contains("total revenue") ||
                    normalized.contains("revenue") ||
                    normalized.contains("income")) {

                Long amount = getTotalRevenue();

                String reply = (amount >= 0)
                        ? "Your total revenue so far is ₹" + amount + "."
                        : "Unable to fetch revenue.";

                saveMessage(sessionId, "ai", reply);
                return reply;
            }


            saveMessage(sessionId,"user",userMessage);
            RestTemplate restTemplate = new RestTemplate();
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> request = Map.of(
                    "contents", new Object[]{
                            Map.of("parts", new Object[]{
                                    Map.of("text","Explain in 2 lines: " + userMessage)
                            })
                    });

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(request), headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    geminiUrl + apiKey,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            var json = mapper.readTree(response.getBody());

            String aiReply= json.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText("No response");
            redisTemplate.opsForValue().set(userMessage.trim(),aiReply.trim(),1, TimeUnit.DAYS);
            saveMessage(sessionId,"ai",aiReply);
            return aiReply;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error calling Gemini: " + e.getMessage();
        }
    }

    public void saveMessage(String sessionId,String role,String content) {
        AiModel aimodel = new AiModel();
        aimodel.setSessionId(sessionId);
        aimodel.setRole(role);
        aimodel.setMessage(content);
        repo.save(aimodel);
    }

    public List<AiModel> getHistory(String sessionId) {
        return repo.findBySessionIdOrderByCreatedAtAsc(sessionId);
    }

    public void deleteHistory(String sessionId) {
        repo.deleteAll(repo.findBySessionIdOrderByCreatedAtAsc(sessionId));
    }

    public Set<String> getCacheKeys() {
        return redisTemplate.keys("*");
    }

    public void clearCache() {
        Set<String> keys=redisTemplate.keys("*");
        if(keys != null&&!keys.isEmpty()){
            redisTemplate.delete(keys);
        }
    }
}
