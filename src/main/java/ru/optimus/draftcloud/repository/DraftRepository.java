package ru.optimus.draftcloud.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.optimus.draftcloud.model.Draft;

import java.util.Optional;

public interface DraftRepository extends JpaRepository<Draft, Long> {
    Optional<Draft> findByKey(String key);

    boolean existsByKey(String key);
}