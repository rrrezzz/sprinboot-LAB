package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByProjectOwnerId(Long projectOwnerId);

    boolean existsByProjectTitleIgnoreCaseAndProjectOwnerId(String projectTitle, Long projectOwnerId);

    boolean existsByProjectTitleIgnoreCaseAndProjectOwnerIdAndProjectIdNot(
            String projectTitle,
            Long projectOwnerId,
            Long projectId
    );

    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills s WHERE LOWER(s) = LOWER(:skill)")
    List<Project> findProjectsBySkill(@Param("skill") String skill);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.memberIds m " +
           "WHERE p.projectOwnerId = :developerId OR m = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
