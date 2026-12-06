package com.example.rate_limiter;

/*import java.time.Clock;

public class TokenBucket {
    private  double availableTokens ;
    private long refillperSecond ;
    private  final long capacity ;
    private  final Clock clock ;
    long refilmilisecond ;
    public TokenBucket( long capacity, long refillperSecond, Clock clock){
        if(capacity <= 0)
            throw new IllegalArgumentException("Capacity should be > 0");
        if(refillperSecond <= 0)
            throw new IllegalArgumentException("Refill per Second should be >= 0");
        this.refillperSecond = refillperSecond;
        this.capacity= capacity;
        this.availableTokens = capacity;

        this.clock = clock;
        refilmilisecond = clock.millis();

    }

    private synchronized void refill(){
        long currentTime = clock.millis();
        if(currentTime <= refilmilisecond)
            return;
        double timeElasped = (currentTime -  refilmilisecond) / 1000.00;
        double tokenEarned = refillperSecond * timeElasped;
        availableTokens = Math.min(capacity, availableTokens + tokenEarned);
        refilmilisecond = currentTime;
        System.out.printf("Refilled: tokens=%.2f, lastRefillMillis=%d%n", availableTokens, refilmilisecond);


    }

    public synchronized boolean tokensConsume(double tokens){
        if(tokens <= 0)
            throw new IllegalArgumentException("Value should be positive");
        refill();
        //System.out.printf("Consume requested=%.2f -> allowed=%s, remaining=%.2f%n", tokens, allowed, availableTokens);
        if(tokens <= availableTokens)
        {
            availableTokens -= tokens;
            return true;
        }
        return false;

    }

}*/
