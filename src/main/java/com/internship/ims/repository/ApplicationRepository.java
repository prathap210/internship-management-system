package com.internship.ims.repository;

import com.internship.ims.entity.Application;
import com.internship.ims.entity.Job;
import com.internship.ims.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByStudent(User student);

    List<Application> findByJob(Job job);

    List<Application> findByStudentAndStatus(User student, Application.ApplicationStatus status);

    Optional<Application> findByStudentAndJob(User student, Job job);

    boolean existsByStudentAndJob(User student, Job job);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.student = :student")
    long countByStudent(@Param("student") User student);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.student = :student AND a.status = :status")
    long countByStudentAndStatus(@Param("student") User student,
                                  @Param("status") Application.ApplicationStatus status);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.employer = :employer")
    long countByEmployer(@Param("employer") User employer);

    @Query("SELECT a FROM Application a JOIN FETCH a.job j JOIN FETCH a.student s WHERE j.employer = :employer")
    List<Application> findByJobEmployer(@Param("employer") User employer);
}
