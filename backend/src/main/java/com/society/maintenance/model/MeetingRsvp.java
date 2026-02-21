package com.society.maintenance.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"meeting_id", "resident_id"}))
public class MeetingRsvp {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Meeting meeting;

    @ManyToOne(optional = false)
    private User resident;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MeetingResponse response;
}
