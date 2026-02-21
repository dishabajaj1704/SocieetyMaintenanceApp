package com.society.maintenance.repository;

import com.society.maintenance.model.Meeting;
import com.society.maintenance.model.MeetingRsvp;
import com.society.maintenance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MeetingRsvpRepository extends JpaRepository<MeetingRsvp, Long> {
    Optional<MeetingRsvp> findByMeetingAndResident(Meeting meeting, User resident);
    List<MeetingRsvp> findByResident(User resident);
}
