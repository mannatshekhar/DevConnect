package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Database operations for Project entities.
 * save / findById / findAll / existsById come from JpaRepository.
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Derived Query : used for the duplicate rule "one owner cannot have two projects
     * with the same title". owner.developerId is navigated through the relationship.
     */
    Optional<Project> findByOwnerDeveloperIdAndTitleIgnoreCase(Long ownerId, String title);

    /**
     * Projects whose tech stack contains the given skill (case insensitive).
     * DISTINCT so a project is never returned twice because of the join.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s" +
            " WHERE LOWER(s.name) = LOWER(:skillName)" +
            " ORDER BY p.projectId")
    List<Project> findProjectsBySkill(@Param("skillName") String skill);

    /**
     * All projects a developer is linked to: projects they own (Project.owner)
     * plus projects they are a member of (ProjectMember.developer).
     * LEFT JOIN so owned projects without members are still found, DISTINCT so a
     * project is not repeated when the owner is also listed as a member.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m" +
            " WHERE p.owner.developerId = :developerId" +
            " OR m.developer.developerId = :developerId" +
            " ORDER BY p.projectId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
