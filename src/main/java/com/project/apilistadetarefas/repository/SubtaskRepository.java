package com.project.apilistadetarefas.repository;

import com.project.apilistadetarefas.entity.Subtask;
import com.project.apilistadetarefas.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubtaskRepository extends JpaRepository<Subtask, Long> {

    List<Subtask> findByTaskOrderByPositionAscIdAsc(Task task);

    Optional<Subtask> findByIdAndTask(Long id, Task task);

    List<Subtask> findAllByIdInAndTask(List<Long> ids, Task task);

    boolean existsByTaskAndCompletedFalse(Task task);

    @Query("select coalesce(max(s.position), 0) from Subtask s where s.task = :task")
    int maxPositionByTask(@Param("task") Task task);
}