package ru.optimus.draftcloud.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import io.github.bucket4j.local.LocalBucket;
import lombok.Getter;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class BucketConfig {

    private final Map<String, Bucket> userBuckets = new ConcurrentHashMap<>();
    private final Map<String, Long> lastRefillTimes = new ConcurrentHashMap<>();

    private Bucket createNewBucket() {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(6, Refill.intervally(1, Duration.ofMinutes(10))))
                .build();
    }

    public Bucket getOrCreateBucket(String userKey) {
        return userBuckets.computeIfAbsent(userKey, key -> createNewBucket());
    }

    public TokenRefillInfo getTokenRefillInfo(String userKey) {
        Bucket bucket = getOrCreateBucket(userKey);

        if (bucket instanceof LocalBucket localBucket) {

            long availableTokens = localBucket.getAvailableTokens();

            if (availableTokens > 0) {
                return new TokenRefillInfo(availableTokens, 0);
            }

            long currentTime = System.currentTimeMillis();
            long refillPeriod = Duration.ofMinutes(10).toMillis();

            Long lastRefill = lastRefillTimes.computeIfAbsent(userKey, k -> currentTime);

            long nextRefillTime = lastRefill + refillPeriod;
            long timeUntilNextToken = Math.max(0, nextRefillTime - currentTime);

            return new TokenRefillInfo(availableTokens, timeUntilNextToken / 1000);
        }

        return new TokenRefillInfo(0, 600);
    }

    public ConsumptionResult tryConsume(String userKey) {
        Bucket bucket = getOrCreateBucket(userKey);
        boolean consumed = bucket.tryConsume(1);

        if (consumed) {
            long currentTime = System.currentTimeMillis();
            lastRefillTimes.put(userKey, currentTime);
        }

        long availableTokens = bucket.getAvailableTokens();
        TokenRefillInfo refillInfo = getTokenRefillInfo(userKey);

        return new ConsumptionResult(consumed, availableTokens, refillInfo);
    }

    @Getter
    public static class TokenRefillInfo {
        private final long availableTokens;
        private final long secondsUntilNextToken;

        public TokenRefillInfo(long availableTokens, long secondsUntilNextToken) {
            this.availableTokens = availableTokens;
            this.secondsUntilNextToken = secondsUntilNextToken;
        }

        public String getFormattedTime() {
            if (secondsUntilNextToken <= 0) return "сейчас";

            long minutes = secondsUntilNextToken / 60;
            long seconds = secondsUntilNextToken % 60;

            if (minutes > 0) {
                return String.format("%d мин %d сек", minutes, seconds);
            }
            return String.format("%d сек", seconds);
        }
    }

    @Getter
    public static class ConsumptionResult {
        private final boolean consumed;
        private final long availableTokens;
        private final TokenRefillInfo refillInfo;

        public ConsumptionResult(boolean consumed, long availableTokens, TokenRefillInfo refillInfo) {
            this.consumed = consumed;
            this.availableTokens = availableTokens;
            this.refillInfo = refillInfo;
        }

    }
}