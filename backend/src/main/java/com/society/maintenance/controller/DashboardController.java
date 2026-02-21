package com.society.maintenance.controller;

import com.society.maintenance.model.Complaint;
import com.society.maintenance.model.ComplaintStatus;
import com.society.maintenance.model.DueStatus;
import com.society.maintenance.model.Role;
import com.society.maintenance.model.User;
import com.society.maintenance.repository.*;
import com.society.maintenance.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final MaintenanceDueRepository maintenanceDueRepository;
    private final NoticeRepository noticeRepository;
    private final MeetingRepository meetingRepository;
    private final ComplaintRepository complaintRepository;
    private final CurrentUserService currentUserService;

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        User currentUser = currentUserService.getCurrentUser();
        Map<String, Object> data = new HashMap<>();

        if (currentUser.getRole() == Role.ADMIN) {
            data.put("dueCount", maintenanceDueRepository.countByStatus(DueStatus.DUE));
            data.put("paidCount", maintenanceDueRepository.countByStatus(DueStatus.PAID));
            data.put("openComplaints", complaintRepository.countByStatus(ComplaintStatus.OPEN));
            data.put("inProgressComplaints", complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS));
            data.put("resolvedComplaints", complaintRepository.countByStatus(ComplaintStatus.RESOLVED));
        } else {
            data.put("dues", maintenanceDueRepository.findByResidentOrderByDueYearDescDueMonthDesc(currentUser));
            List<Complaint> myComplaints = complaintRepository.findByResidentOrderByCreatedAtDesc(currentUser);
            data.put("myComplaints", myComplaints);
            data.put("openComplaints", myComplaints.stream().filter(c -> c.getStatus() == ComplaintStatus.OPEN).count());
            data.put("inProgressComplaints", myComplaints.stream().filter(c -> c.getStatus() == ComplaintStatus.IN_PROGRESS).count());
            data.put("resolvedComplaints", myComplaints.stream().filter(c -> c.getStatus() == ComplaintStatus.RESOLVED).count());
        }

        data.put("recentNotices", noticeRepository.findTop5ByOrderByCreatedAtDesc());
        data.put("upcomingMeetings", meetingRepository.findTop5ByMeetingDateAfterOrderByMeetingDateAsc(LocalDateTime.now()));

        return data;
    }
}
