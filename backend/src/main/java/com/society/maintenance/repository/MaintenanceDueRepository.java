package com.society.maintenance.repository;

import com.society.maintenance.model.DueStatus;
import com.society.maintenance.model.MaintenanceDue;
import com.society.maintenance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaintenanceDueRepository extends JpaRepository<MaintenanceDue, Long> {
    List<MaintenanceDue> findByResidentOrderByDueYearDescDueMonthDesc(User resident);
    Optional<MaintenanceDue> findByResidentAndDueMonthAndDueYear(User resident, Integer month, Integer year);
    long countByStatus(DueStatus status);
    List<MaintenanceDue> findAllByOrderByDueYearDescDueMonthDesc();
}
