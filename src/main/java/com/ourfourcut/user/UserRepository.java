package com.ourfourcut.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);

    @Query("""
            select u
            from User u
            order by u.isApproved asc, u.createdAt desc
            """)
    List<User> findAllOrderByApprovalAndCreatedAt();
}
