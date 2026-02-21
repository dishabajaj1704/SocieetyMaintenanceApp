package com.society.maintenance.repository;

import com.society.maintenance.model.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    List<Notice> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrderByCreatedAtDesc(String title, String content);
    List<Notice> findTop5ByOrderByCreatedAtDesc();
    List<Notice> findAllByOrderByCreatedAtDesc();
}
