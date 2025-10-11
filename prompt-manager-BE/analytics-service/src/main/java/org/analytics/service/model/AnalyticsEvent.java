package org.analytics.service.model;

import lombok.*;
import javax.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "analytics_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventType; // e.g., "PROMPT_FAVORITED"

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long promptId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private Instant timestamp;
}
