import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Week__1_2 {
    // TokenBucket class
    static class TokenBucket {
        private final int maxTokens;
        private final int refillRate; // tokens per hour
        private AtomicInteger tokens;
        private long lastRefillTime;

        TokenBucket(int maxTokens, int refillRate) {
            this.maxTokens = maxTokens;
            this.refillRate = refillRate;
            this.tokens = new AtomicInteger(maxTokens);
            this.lastRefillTime = System.currentTimeMillis();
        }

        synchronized boolean allowRequest() {
            refill();
            if (tokens.get() > 0) {
                tokens.decrementAndGet();
                return true;
            }
            return false;
        }

        private void refill() {
            long now = System.currentTimeMillis();
            long elapsed = now - lastRefillTime;
            if (elapsed >= 3600_000) { // 1 hour
                tokens.set(maxTokens);
                lastRefillTime = now;
            }
        }

        int getRemainingTokens() {
            refill();
            return tokens.get();
        }

        long getResetTime() {
            return lastRefillTime + 3600_000;
        }

        int getUsedTokens() {
            return maxTokens - tokens.get();
        }
    }

    // clientId -> TokenBucket
    private Map<String, TokenBucket> clientBuckets = new ConcurrentHashMap<>();

    // Initialize client
    public void registerClient(String clientId) {
        clientBuckets.put(clientId, new TokenBucket(1000, 1000));
    }

    // Check rate limit
    public String checkRateLimit(String clientId) {
        TokenBucket bucket = clientBuckets.get(clientId);
        if (bucket == null) return "Client not registered";

        if (bucket.allowRequest()) {
            return "Allowed (" + bucket.getRemainingTokens() + " requests remaining)";
        } else {
            long retryAfter = (bucket.getResetTime() - System.currentTimeMillis()) / 1000;
            return "Denied (0 requests remaining, retry after " + retryAfter + "s)";
        }
    }

    // Get status
    public String getRateLimitStatus(String clientId) {
        TokenBucket bucket = clientBuckets.get(clientId);
        if (bucket == null) return "Client not registered";

        return "{used: " + bucket.getUsedTokens() +
                ", limit: 1000, reset: " + bucket.getResetTime() + "}";
    }

    // Demo
    public static void main(String[] args) {
        Week__1_2 limiter = new Week__1_2();

        limiter.registerClient("abc123");

        // Simulate requests
        for (int i = 0; i < 3; i++) {
            System.out.println(limiter.checkRateLimit("abc123"));
        }

        // Exhaust tokens
        for (int i = 0; i < 997; i++) {
            limiter.checkRateLimit("abc123");
        }

        // Exceed limit
        System.out.println(limiter.checkRateLimit("abc123"));

        // Status
        System.out.println(limiter.getRateLimitStatus("abc123"));
    }
}
