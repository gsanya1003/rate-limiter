/*package com.example.rate_limiter.repository;

import com.example.rate_limiter.entity.RateLimiter;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RateLimiterRepo extends JpaRepository<RateLimiter, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM RateLimiter b WHERE b.bucketKey = :bucketKey")
    Optional<RateLimiter> findByIdForUpdate(@Param("bucketKey") String bucketKey);

   // @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT * FROM ratelimiter WHERE bucketkey = :bucketKey FOR UPDATE", nativeQuery = true)
    Optional<RateLimiter> findByBucketKeyForUpdate(@Param("bucketKey") String bucketKey);
}*/
