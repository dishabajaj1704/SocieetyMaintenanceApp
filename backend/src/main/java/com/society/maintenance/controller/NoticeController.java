package com.society.maintenance.controller;

import com.society.maintenance.dto.NoticeRequest;
import com.society.maintenance.model.Notice;
import com.society.maintenance.repository.NoticeRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeRepository noticeRepository;

    @GetMapping
    public List<Notice> getNotices(@RequestParam(required = false) String q) {
        if (q != null && !q.isBlank()) {
            return noticeRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrderByCreatedAtDesc(q, q);
        }
        return noticeRepository.findAllByOrderByCreatedAtDesc();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Notice createNotice(@Valid @RequestBody NoticeRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Notice notice = Notice.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .createdAt(now)
                .updatedAt(now)
                .build();
        return noticeRepository.save(notice);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Notice updateNotice(@PathVariable Long id, @Valid @RequestBody NoticeRequest request) {
        Notice notice = noticeRepository.findById(id).orElseThrow(() -> new RuntimeException("Notice not found"));
        notice.setTitle(request.getTitle());
        notice.setContent(request.getContent());
        notice.setUpdatedAt(LocalDateTime.now());
        return noticeRepository.save(notice);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteNotice(@PathVariable Long id) {
        noticeRepository.deleteById(id);
    }
}
