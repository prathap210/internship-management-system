package com.internship.ims.service;

import com.internship.ims.entity.Bookmark;
import com.internship.ims.entity.Job;
import com.internship.ims.entity.User;
import com.internship.ims.repository.BookmarkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;

    public BookmarkService(BookmarkRepository bookmarkRepository) {
        this.bookmarkRepository = bookmarkRepository;
    }

    public boolean toggleBookmark(User student, Job job) {
        if (bookmarkRepository.existsByStudentAndJob(student, job)) {
            bookmarkRepository.deleteByStudentAndJob(student, job);
            return false; // removed
        } else {
            Bookmark bookmark = Bookmark.builder().student(student).job(job).build();
            bookmarkRepository.save(bookmark);
            return true; // added
        }
    }

    public List<Bookmark> getBookmarksByStudent(User student) {
        return bookmarkRepository.findByStudent(student);
    }

    public boolean isBookmarked(User student, Job job) {
        return bookmarkRepository.existsByStudentAndJob(student, job);
    }
}
