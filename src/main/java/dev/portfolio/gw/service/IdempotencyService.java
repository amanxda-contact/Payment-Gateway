package dev.portfolio.gw.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.portfolio.gw.domain.IdempotencyKeyEntity;
import dev.portfolio.gw.repo.IdemRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IdempotencyService {
    private final IdemRepo repo;
    private final ObjectMapper om = new ObjectMapper();

    public Optional<String> findResponse(String key, String scope) {
        return repo.findByIdempotencyKeyAndScope(key, scope).map(IdempotencyKeyEntity::getResponseJson);
    }

    public void saveResponse(String key, String scope, Object response) {
        try {
            String json = om.writeValueAsString(response);
            IdempotencyKeyEntity e = IdempotencyKeyEntity.builder()
                    .idempotencyKey(key)
                    .scope(scope)
                    .responseJson(json)
                    .createdAt(Instant.now())
                    .build();
            repo.save(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
