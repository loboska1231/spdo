package org.spdo.backend.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.spdo.backend.models.enums.StageType;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="stages", uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_stage_lifecycle_order",
            columnNames = {"lifecycle_id", "order_number"})
    }
)
public class Stage {
    private Integer baseHours;
    private Integer extraEmployees = 0;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StageType type;

    @Column(name = "duration_hours", nullable = false)
    private Integer durationHours;

    @Column(name = "order_number", nullable = false)
    private Integer orderNumber;

    @Column(name = "required_employees", nullable = false)
    private Integer requiredEmployees = 0;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lifecycle_id", nullable = false)
    private Lifecycle lifecycle;
}
