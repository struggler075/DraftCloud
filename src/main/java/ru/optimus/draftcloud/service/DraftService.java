package ru.optimus.draftcloud.service;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import ru.optimus.draftcloud.config.BucketConfig;
import ru.optimus.draftcloud.dto.DraftDto;
import ru.optimus.draftcloud.exc.DraftNotFoundException;
import ru.optimus.draftcloud.model.Draft;
import ru.optimus.draftcloud.repository.DraftRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@AllArgsConstructor
public class DraftService {

    private final DraftRepository draftRepository;
    private final BucketConfig bucket;
    private final RedisTemplate<String, Object> redisTemplate;


    public Draft getDraft(String key) {

        Draft draft = draftRepository.findByKey(key)
                .orElseThrow(() -> new DraftNotFoundException("Черновик не найден!"));

        incrementWithTTL("total-search", 1L, 24);

        return draft;
    }

    public void incrementWithTTL(String key, long delta, long ttlValue) {
        Long newValue = redisTemplate.opsForValue().increment(key, delta);

        if (newValue != null && newValue == delta) {
            redisTemplate.expire(key, ttlValue, TimeUnit.HOURS);
        }
    }

    @Scheduled(cron = "0 59 23 * * *", zone = "Europe/Moscow")
    public void clearCachingToDay(){
        redisTemplate.opsForValue().set("total-search", 0);

    }

    public ResponseEntity<Long> findTotalPerDay() {
        Object value = redisTemplate.opsForValue().get("total-search");
        if (value == null) {
            return ResponseEntity.ok(0L);
        }
        return ResponseEntity.ok(((Number) value).longValue());
    }

    @Transactional
    public ResponseEntity<Map<String, Object>> create(@Valid DraftDto draftDto, BindingResult bindingResult, String userKey, String requestID) {


        BucketConfig.ConsumptionResult consume = bucket.tryConsume(userKey);


        Map<String, Object> response = new HashMap<>();

        if (draftRepository.existsByKey(draftDto.key())) {
            response.put("success", false);
            response.put("message", "Ключ уже существует!");
            return ResponseEntity.ok(response);
        }

        if (!consume.isConsumed()) {

            response.put("success", false);
            response.put("message", "Вы превысили лимит создания черновиков, следующий черновик вы сможете создать через %s"
                    .formatted(bucket.getTokenRefillInfo(userKey).getFormattedTime()));

            return ResponseEntity.status(429).body(response);
        }

        if (bindingResult.hasErrors()) {
            response.put("errors", bindingResult.getAllErrors());
            response.put("success", false);
            response.put("body", null);
        } else {

            Draft draft = new Draft();
            draft.setKey(draftDto.key());
            draft.setDraftDescription(draftDto.draftDescription());

            response.put("success", true);
            response.put("body", draftRepository.save(draft));
            response.put("message", "Черновик успешно создан!");

        }
        return ResponseEntity.ok(response);

    }

    public ResponseEntity<Map<String, Object>> findDraft(String key) {
        Draft draft = getDraft(key);

        if (draft == null) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> response = new HashMap<>();

        response.put("success", true);
        response.put("body", DraftDto.builder()
                .id(draft.getId())
                .key(draft.getKey())
                .draftDescription(draft.getDraftDescription())
                .build());
        return ResponseEntity.ok(response);
    }

    public Long count() {
        return draftRepository.count();
    }

    public ResponseEntity<Long> bucketValue(String userKey) {
        return ResponseEntity.ok(bucket.getOrCreateBucket(userKey).getAvailableTokens());
    }
}
