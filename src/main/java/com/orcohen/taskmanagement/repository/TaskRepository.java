package com.orcohen.taskmanagement.repository;

import com.orcohen.taskmanagement.model.Status;
import com.orcohen.taskmanagement.model.Task;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    boolean existsByTitleAndCreatedAtBetween(
            String title,
            Instant startInclusive,
            Instant endInclusive
    );

    boolean existsByTitleAndCreatedAtBetweenAndIdNot(
            String title,
            Instant startInclusive,
            Instant endInclusive,
            Long id
    );

    List<Task> findByStatus(Status status);
}
