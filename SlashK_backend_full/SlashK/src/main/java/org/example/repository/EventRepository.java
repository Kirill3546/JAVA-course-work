package org.example.repository;

import org.example.model.Event;
import org.example.model.EventType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    /** Всі івенти конкретної експозиції */
    List<Event> findByExpositionId(Long expositionId);

    /** Фільтр по бізнес-типу: виставки або івенти */
    List<Event> findByType(EventType type);

    /** Комбінований фільтр */
    List<Event> findByExpositionIdAndType(Long expositionId, EventType type);
}
