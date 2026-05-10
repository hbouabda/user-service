package com.livelikelocal.userservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "guide_availability")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GuideAvailability {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "availability_id", columnDefinition = "uuid")
    private UUID availabilityId;

    @Column(name = "guide_id", nullable = false, columnDefinition = "uuid")
    private UUID guideId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guide_id", insertable = false, updatable = false)
    private User guide;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Column(name = "is_available", nullable = false)
    @Builder.Default
    private Boolean isAvailable = true;
}
