package com.society.maintenance.repository;

import com.society.maintenance.model.Meeting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {
    List<Meeting> findAllByOrderByMeetingDateAsc();
    List<Meeting> findTop5ByMeetingDateAfterOrderByMeetingDateAsc(LocalDateTime now);
}
