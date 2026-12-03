package com.internship.ims.repository;

import com.internship.ims.entity.Resume;
import com.internship.ims.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {
    Optional<Resume> findByUser(User user);
    boolean existsByUser(User user);
}
