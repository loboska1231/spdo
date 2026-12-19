package org.spdo.backend.models;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "stage_history", indexes = {
        @Index(name = "idx_history_machine_started", columnList = "machine_id, started_at")
})
public class StageHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    // Snapshot: edits to Stage.durationHours do not change a stage already in progress.
    @Column(name = "duration_hours_snapshot", nullable = false)
    private Integer durationHoursSnapshot;

    @Column(name = "required_employees_snapshot", nullable = false)
    private Integer requiredEmployeesSnapshot;

    @Column(name = "stage_name_snapshot", nullable = false)
    private String stageNameSnapshot;
}

