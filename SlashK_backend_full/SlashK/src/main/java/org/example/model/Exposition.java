package org.example.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Експозиція — тематична добірка артефактів.
 * Категорія є необов'язковою (може бути і не бути).
 */
@Entity
@Table(name = "expositions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Exposition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    /** Категорія необов'язкова — можна прив'язати або залишити null */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    /** Артефакти що входять до цієї експозиції */
    @ManyToMany
    @JoinTable(
            name = "exposition_artifacts",
            joinColumns = @JoinColumn(name = "exposition_id"),
            inverseJoinColumns = @JoinColumn(name = "artifact_id")
    )
    @Builder.Default
    private List<Artifact> artifacts = new ArrayList<>();

    /** Івенти / виставки прив'язані до цієї експозиції */
    @OneToMany(mappedBy = "exposition", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Event> events = new ArrayList<>();
}
