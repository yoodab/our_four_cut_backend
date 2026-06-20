package com.ourfourcut.frame;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserSavedFrameRepository extends JpaRepository<UserSavedFrame, Long> {
    boolean existsByUserIdAndFrameId(Long userId, Long frameId);

    @org.springframework.data.jpa.repository.Modifying
    @Query("delete from UserSavedFrame usf where usf.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);

    @org.springframework.data.jpa.repository.Modifying
    @Query("delete from UserSavedFrame usf where usf.frame.id in :frameIds")
    void deleteAllByFrameIds(@Param("frameIds") java.util.List<Long> frameIds);

    @Query("""
            select usf
            from UserSavedFrame usf
            join fetch usf.frame f
            left join fetch f.user
            where usf.user.id = :userId
            order by usf.savedAt desc
            """)
    List<UserSavedFrame> findAllByUserIdWithFrame(@Param("userId") Long userId);
}
