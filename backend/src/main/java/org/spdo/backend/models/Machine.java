package org.spdo.backend.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.spdo.backend.models.enums.MachineStatus;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@org.hibernate.annotations.SQLRestriction("archived = false")
@Table(name="machines")
public class Machine {
    private boolean archived;
    private Instant registeredAt = Instant.now();
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    private MachineStatus status;

    @ManyToOne
    @JoinColumn(name = "current_stage_id")
    private Stage currentStage;

    @Column(name="stage_started_at")
    private Instant stageStartedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lifecycle_id")
    private Lifecycle lifecycle;
}
