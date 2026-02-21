package com.society.maintenance.controller;

import com.society.maintenance.dto.MaintenanceGenerateRequest;
import com.society.maintenance.dto.UpdateDueStatusRequest;
import com.society.maintenance.model.DueStatus;
import com.society.maintenance.model.MaintenanceDue;
import com.society.maintenance.model.Role;
import com.society.maintenance.model.User;
import com.society.maintenance.repository.MaintenanceDueRepository;
import com.society.maintenance.repository.UserRepository;
import com.society.maintenance.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceDueRepository maintenanceDueRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    @PostMapping("/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public List<MaintenanceDue> generateMonthlyDues(@Valid @RequestBody MaintenanceGenerateRequest request) {
        List<User> residents = userRepository.findByRole(Role.RESIDENT);
        List<MaintenanceDue> generated = new ArrayList<>();

        for (User resident : residents) {
            maintenanceDueRepository.findByResidentAndDueMonthAndDueYear(resident, request.getMonth(), request.getYear())
                    .ifPresentOrElse(generated::add, () -> {
                        MaintenanceDue due = MaintenanceDue.builder()
                                .resident(resident)
                                .amount(request.getAmount())
                                .dueMonth(request.getMonth())
                                .dueYear(request.getYear())
                                .status(DueStatus.DUE)
                                .dueDate(LocalDate.of(request.getYear(), request.getMonth(), 10))
                                .build();
                        generated.add(maintenanceDueRepository.save(due));
                    });
        }

        return generated;
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('RESIDENT')")
    public List<MaintenanceDue> myDues() {
        User currentUser = currentUserService.getCurrentUser();
        return maintenanceDueRepository.findByResidentOrderByDueYearDescDueMonthDesc(currentUser);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<MaintenanceDue> allDues() {
        return maintenanceDueRepository.findAllByOrderByDueYearDescDueMonthDesc();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public MaintenanceDue updateDueStatus(@PathVariable Long id, @Valid @RequestBody UpdateDueStatusRequest request) {
        MaintenanceDue due = maintenanceDueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Due not found"));
        due.setStatus(request.getStatus());
        due.setPaidAt(request.getStatus() == DueStatus.PAID ? LocalDateTime.now() : null);
        return maintenanceDueRepository.save(due);
    }
}
