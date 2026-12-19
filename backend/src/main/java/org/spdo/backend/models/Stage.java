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
@Table(name="stages")
public class Stage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    @Enumerated(EnumType.STRING)
    private StageType type;
    @Column(name = "duration_hours")
    private Integer durationHours;
    @Column(name="order_number")
    private Integer orderNumber;
    @Column(name = "required_employees")
    private Integer requiredEmployees;

    @ManyToOne
    private Lifecycle lifecycle;
}
