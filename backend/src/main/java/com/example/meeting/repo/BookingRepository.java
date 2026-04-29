package com.example.meeting.repo;

import com.example.meeting.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserIdOrderByStartTimeDesc(Long userId);

    @Query("select b from Booking b where b.roomId = :roomId " +
            "and b.startTime < :end and b.endTime > :start order by b.startTime")
    List<Booking> findOverlapping(@Param("roomId") Long roomId,
                                  @Param("start") LocalDateTime start,
                                  @Param("end") LocalDateTime end);
}
