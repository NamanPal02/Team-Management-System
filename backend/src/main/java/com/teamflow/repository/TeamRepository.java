package com.teamflow.repository;
import com.teamflow.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;


public interface TeamRepository extends JpaRepository<Team , Long> {
        boolean existsByManager_Id(Long managerId);
}
