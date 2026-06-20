package com.ourfourcut.frame;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FrameRepository extends JpaRepository<Frame, Long> {

    List<Frame> findByUserId(Long userId);

    @Query("""
            select f
            from Frame f
            where f.user is null
            order by f.createdAt desc
            """)
    List<Frame> findCommonFrames();

    @Query("""
            select f
            from Frame f
            where f.user is null
              and f.frameMode = :mode
            order by f.createdAt desc
            """)
    List<Frame> findTemplatesByMode(@Param("mode") FrameMode mode);

    @Query("""
            select f
            from Frame f
            where f.isPublic = true
              and (f.user is null or f.user.id <> :userId)
              and not exists (
                select 1
                from UserSavedFrame usf
                where usf.user.id = :userId
                  and usf.frame.id = f.id
              )
            order by f.createdAt desc
            """)
    List<Frame> findStoreFrames(@Param("userId") Long userId);
}
