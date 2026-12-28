package com.teamflow.repository;

import com.teamflow.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository
        extends JpaRepository<Task, Long> {

    List<Task> findByAssignedToId(Long userId);

    boolean existsByProject_Team_IdAndAssignedTo_Id(
            Long teamId, Long userId);

    boolean existsByProject_Id(Long projectId);

    boolean existsByAssignedTo_Id(Long userId);
}