package com.society.maintenance.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"resident_id", "dueMonth", "dueYear"}))
public class MaintenanceDue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private User resident;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private Integer dueMonth;

    @Column(nullable = false)
    private Integer dueYear;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DueStatus status;

    @Column(nullable = false)
    private LocalDate dueDate;

    private LocalDateTime paidAt;
}
