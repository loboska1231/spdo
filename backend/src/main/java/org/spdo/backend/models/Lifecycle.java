package org.spdo.backend.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="lifecycles")
public class Lifecycle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    @Column(name = "min_working_count")
    private Integer minWorkingCount;

    // Resource capacity belongs to a lifecycle, not to a singleton service field.
    @Column(name = "available_employees", nullable = false)
    private Integer availableEmployees = 0;

    @Column(nullable = false)
    private Integer version =1;

    @ToString.Exclude
    @OneToMany(mappedBy = "lifecycle", fetch = FetchType.LAZY)
    @OrderBy("order_number ASC")
    private List<Stage> stages = new ArrayList<>();
}
