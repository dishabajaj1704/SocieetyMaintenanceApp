package com.society.maintenance.controller;

import com.society.maintenance.dto.ComplaintRequest;
import com.society.maintenance.dto.UpdateComplaintStatusRequest;
import com.society.maintenance.model.Complaint;
import com.society.maintenance.model.ComplaintStatus;
import com.society.maintenance.model.Role;
import com.society.maintenance.model.User;
import com.society.maintenance.repository.ComplaintRepository;
import com.society.maintenance.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintRepository complaintRepository;
    private final CurrentUserService currentUserService;

    @PostMapping
    @PreAuthorize("hasRole('RESIDENT')")
    public Complaint createComplaint(@Valid @RequestBody ComplaintRequest request) {
        User currentUser = currentUserService.getCurrentUser();
        Complaint complaint = Complaint.builder()
                .category(request.getCategory())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .status(ComplaintStatus.OPEN)
                .resident(currentUser)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return complaintRepository.save(complaint);
    }

    @GetMapping
    public List<Complaint> getComplaints() {
        User currentUser = currentUserService.getCurrentUser();
        if (currentUser.getRole() == Role.ADMIN) {
            return complaintRepository.findAll();
        }
        return complaintRepository.findByResidentOrderByCreatedAtDesc(currentUser);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Complaint updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateComplaintStatusRequest request) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
        complaint.setStatus(request.getStatus());
        complaint.setUpdatedAt(LocalDateTime.now());
        return complaintRepository.save(complaint);
    }
}
