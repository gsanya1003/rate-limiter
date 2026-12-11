/*package com.example.rate_limiter.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name="ratelimiter")
public class RateLimiter {


  @Id
  @Column(name = "bucketkey", nullable = false)
    private String bucketKey;

    @Override
    public String toString() {
        return "RateLimiter{" +
                "BucketKey='" + bucketKey + '\'' +
                ", Token=" + Token +
                ", refilmillisec=" + refilmillisec +
                '}';
    }

    public Instant getRefilmillisec() {
        return refilmillisec;
    }

    public void setRefilmillisec(Instant refilmillisec) {
        this.refilmillisec = refilmillisec;
    }

    public RateLimiter(String bucketKey, double token, Instant refilmillisec) {
        this.bucketKey = bucketKey;
        Token = token;
        this.refilmillisec = refilmillisec;
    }

    public RateLimiter() {
    }

    public String getBucketKey() {
        return bucketKey;
    }

    public void setBucketKey(String bucketKey) {
        this.bucketKey = bucketKey;
    }

    public double getToken() {
        return Token;
    }

    public void setToken(double token) {
        Token = token;
    }



    @Column(name = "tokens")
    private double Token;


    @Column(name="refilmillisec")
    private Instant refilmillisec;

}*/
