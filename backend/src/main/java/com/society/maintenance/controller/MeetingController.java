package com.society.maintenance.controller;

import com.society.maintenance.dto.MeetingRequest;
import com.society.maintenance.model.*;
import com.society.maintenance.repository.MeetingRepository;
import com.society.maintenance.repository.MeetingRsvpRepository;
import com.society.maintenance.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/meetings")
@RequiredArgsConstructor
public class MeetingController {

    private final MeetingRepository meetingRepository;
    private final MeetingRsvpRepository meetingRsvpRepository;
    private final CurrentUserService currentUserService;

    @GetMapping
    public List<Meeting> getMeetings() {
        return meetingRepository.findAllByOrderByMeetingDateAsc();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Meeting createMeeting(@Valid @RequestBody MeetingRequest request) {
        Meeting meeting = Meeting.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .location(request.getLocation())
                .meetingDate(request.getMeetingDate())
                .createdAt(LocalDateTime.now())
                .build();
        return meetingRepository.save(meeting);
    }

    @PostMapping("/{id}/rsvp")
    @PreAuthorize("hasRole('RESIDENT')")
    public MeetingRsvp rsvp(@PathVariable Long id, @RequestParam MeetingResponse response) {
        Meeting meeting = meetingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meeting not found"));

        User resident = currentUserService.getCurrentUser();
        MeetingRsvp rsvp = meetingRsvpRepository.findByMeetingAndResident(meeting, resident)
                .orElse(MeetingRsvp.builder().meeting(meeting).resident(resident).build());
        rsvp.setResponse(response);
        return meetingRsvpRepository.save(rsvp);
    }
}
