package com.internship.ims.repository;

import com.internship.ims.entity.Job;
import com.internship.ims.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByEmployer(User employer);

    boolean existsByEmployerAndTitle(User employer, String title);

    List<Job> findByActiveTrue();

    List<Job> findByEmployerAndActiveTrue(User employer);

    @Query("SELECT j FROM Job j WHERE j.active = true AND " +
           "(:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:type IS NULL OR j.type = :type) AND " +
           "(:minStipend IS NULL OR j.stipend >= :minStipend) AND " +
           "(:maxStipend IS NULL OR j.stipend <= :maxStipend) AND " +
           "(:skills IS NULL OR LOWER(j.skills) LIKE LOWER(CONCAT('%', :skills, '%'))) AND " +
           "(:duration IS NULL OR LOWER(j.duration) LIKE LOWER(CONCAT('%', :duration, '%'))) AND " +
           "(:keyword IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Job> searchJobs(@Param("location") String location,
                          @Param("type") Job.JobType type,
                          @Param("minStipend") Double minStipend,
                          @Param("maxStipend") Double maxStipend,
                          @Param("skills") String skills,
                          @Param("duration") String duration,
                          @Param("keyword") String keyword);

    @Query("SELECT COUNT(j) FROM Job j WHERE j.active = true")
    long countActiveJobs();

    @Query("SELECT COUNT(j) FROM Job j WHERE j.employer = :employer AND j.active = true")
    long countByEmployerAndActiveTrue(@Param("employer") User employer);
}
