package com.society.maintenance.repository;

import com.society.maintenance.model.Complaint;
import com.society.maintenance.model.ComplaintStatus;
import com.society.maintenance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByResidentOrderByCreatedAtDesc(User resident);
    long countByStatus(ComplaintStatus status);
}
