package com.example.LLD.RateLimiter;

/*
* Entities
* 1. TokenBucket
* 2. RateLimiter (interface)
* 2a. UserRateLimiter
* 3a. ApiRateLimiter
* 4. RateLimitingResult
* 5. RateLimitingService
* */


import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimiterSystem {
    public static void main(String args[]){
        RateLimiter limiter = new UserRateLimiter(5, 1);
        RateLimitingService service = new RateLimitingService(limiter);

        for(int i=0; i<7; i++){
            RateLimitingResult result = service.isAllowed("user123");
            System.out.println("Request " + i + ": " + result);
        }
    }
}

class TokenBucket{
    private final long capacity;
    private double availableTokens;
    private final double refillRate;
    private long lastRefillTime;

    TokenBucket(long capacity, double refillRate){
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.lastRefillTime = System.currentTimeMillis();
        this.availableTokens = capacity;

    }

    public synchronized RateLimitingResult tryConsume(){
        refill();
        if(availableTokens >= 1){
            availableTokens -= 1;
            return new RateLimitingResult(RateLimitingStatus.ALLOWED, (long) availableTokens, 0);
        }

        // Calculate time until next token is available
        long retryAfterMs = (long) ((1 - availableTokens) / refillRate * 1000);
        return new RateLimitingResult(RateLimitingStatus.REJECTED, (long) availableTokens, retryAfterMs);
    }

    private void refill(){
        long now = System.currentTimeMillis();
        double tokensToAdd = (double) (now - lastRefillTime) /1000 * refillRate;
        availableTokens = Math.min(availableTokens+tokensToAdd, capacity);
        lastRefillTime = now;
    }

}

interface RateLimiter{
    RateLimitingResult allowRequest(String identifier);
}

class UserRateLimiter implements RateLimiter{
    private final Map<String, TokenBucket> tokenBucketMap = new ConcurrentHashMap<>();
    private final long capacity;
    private final double refillRate;

    UserRateLimiter(long capacity, double refillRate){
        this.capacity = capacity;
        this.refillRate = refillRate;
    }

    @Override
    public RateLimitingResult allowRequest(String userId){
        TokenBucket bucket= tokenBucketMap.computeIfAbsent(userId,
                k-> new TokenBucket(capacity, refillRate));

        return bucket.tryConsume();
    }
}

class ApiRateLimiter implements RateLimiter{
    private final Map<String, TokenBucket> tokenBucketMap = new ConcurrentHashMap<>();
    private final long capacity;
    private final double refillRate;

    ApiRateLimiter(long capacity, double refillRate){
        this.capacity = capacity;
        this.refillRate = refillRate;
    }

    @Override
    public RateLimitingResult allowRequest(String apiPath){
        TokenBucket bucket = tokenBucketMap.computeIfAbsent(apiPath,
                k -> new TokenBucket(capacity, refillRate));
        return bucket.tryConsume();
    }
}

enum RateLimitingStatus{
    ALLOWED, REJECTED
}

class RateLimitingResult{
    private final RateLimitingStatus status;
    private final long tokensAvailable;
    private final long retryAfterMs;

    RateLimitingResult(RateLimitingStatus status, long tokensAvailable, long retryAfterMs){
        this.status = status;
        this.tokensAvailable = tokensAvailable;
        this.retryAfterMs = retryAfterMs;
    }

    public RateLimitingStatus getStatus() { return status; }
    public long getTokensAvailable() { return tokensAvailable; }
    public long getRetryAfterMs() { return retryAfterMs; }

    @Override
    public String toString() {
        return "RateLimitingResult{status=" + status + ", tokensAvailable=" + tokensAvailable + ", retryAfterMs=" + retryAfterMs + "}";
    }
}

class RateLimitingService{
    private final RateLimiter rateLimiter;

    RateLimitingService(RateLimiter rateLimiter){
        this.rateLimiter = rateLimiter;
    }

    public RateLimitingResult isAllowed(String identifier){
        return rateLimiter.allowRequest(identifier);
    }

}






