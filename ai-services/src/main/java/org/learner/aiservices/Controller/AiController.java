package org.learner.aiservices.Controller;
import org.learner.aiservices.model.AiModel;
import org.learner.aiservices.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/ai")
public class AiController {

    private final AiService aiService;



    @Autowired
    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat/{sessionId}")
    public ResponseEntity<String> chat(@RequestBody AiModel chatRequest, @PathVariable String sessionId) {
        String reply=aiService.chat(sessionId,chatRequest.getMessage());
        return ResponseEntity.ok().body(reply);
    }

    @GetMapping("/history/{sessionId}")
    public ResponseEntity<List<AiModel>> getHistory(@PathVariable String sessionId) {
        List<AiModel> responses=aiService.getHistory(sessionId);
        return ResponseEntity.ok().body(responses);
    }

    @DeleteMapping("history/{sessionId}")
    public ResponseEntity<String> deleteHistory(@PathVariable String sessionId) {
        aiService.deleteHistory(sessionId);
        return ResponseEntity.ok().body("History cleared for session id "+sessionId);
    }

    @GetMapping("/cache/keys")
    public ResponseEntity<Set<String>> getCacheKeys() {
        Set<String> cache=aiService.getCacheKeys();
        return ResponseEntity.ok().body(cache);
    }

    @DeleteMapping("cache/clear")
    public ResponseEntity<String> clearCache() {
        aiService.clearCache();
        return ResponseEntity.ok().body("Redis cache cleared successfully!");
    }

}
