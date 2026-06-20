package com.ourfourcut.upload;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface UploadRepository extends JpaRepository<Upload, Long> {

    @Query("""
            select u
            from Upload u
            join fetch u.user usr
            where (:userId is null or usr.id = :userId)
            order by u.createdAt desc
            """)
    List<Upload> findAllAdmin(@Param("userId") Long userId);

    List<Upload> findByExpiredAtBefore(LocalDateTime now);

    @Query("""
            select u
            from Upload u
            join fetch u.user usr
            where u.id = :id
            """)
    Upload findByIdWithUser(@Param("id") Long id);

    @Query("""
            select u
            from Upload u
            join fetch u.user usr
            where usr.id = :userId
            order by u.createdAt desc
            """)
    List<Upload> findByUserIdWithUser(@Param("userId") Long userId);
}

