package org.example.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Івент — захід пов'язаний з конкретною Експозицією.
 * Тип визначає бізнес-роль: EXHIBITION (виставка) або EVENT (разовий захід).
 */
@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "event_date", nullable = false)
    private LocalDateTime eventDate;

    /** Бізнес-тип: EXHIBITION — виставка, EVENT — разовий захід */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType type;

    /** Кожен івент/виставка прив'язаний до конкретної Експозиції */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exposition_id", nullable = false)
    private Exposition exposition;
}
