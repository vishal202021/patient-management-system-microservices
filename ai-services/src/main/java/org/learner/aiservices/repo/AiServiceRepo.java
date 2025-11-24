package org.learner.aiservices.repo;

import org.learner.aiservices.model.AiModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AiServiceRepo extends JpaRepository<AiModel, UUID>{
    List<AiModel> findBySessionIdOrderByCreatedAtAsc(String sessionId);
}
