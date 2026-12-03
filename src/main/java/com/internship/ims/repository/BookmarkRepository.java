package com.internship.ims.repository;

import com.internship.ims.entity.Bookmark;
import com.internship.ims.entity.Job;
import com.internship.ims.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    List<Bookmark> findByStudent(User student);
    Optional<Bookmark> findByStudentAndJob(User student, Job job);
    boolean existsByStudentAndJob(User student, Job job);
    void deleteByStudentAndJob(User student, Job job);
}
