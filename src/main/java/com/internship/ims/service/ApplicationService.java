package com.internship.ims.service;

import com.internship.ims.entity.Application;
import com.internship.ims.entity.Job;
import com.internship.ims.entity.Notification;
import com.internship.ims.entity.User;
import com.internship.ims.repository.ApplicationRepository;
import com.internship.ims.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    public ApplicationService(ApplicationRepository applicationRepository,
                               NotificationRepository notificationRepository,
                               EmailService emailService) {
        this.applicationRepository = applicationRepository;
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }

    public Application applyForJob(User student, Job job, String coverLetter) {
        if (applicationRepository.existsByStudentAndJob(student, job)) {
            throw new IllegalStateException("You have already applied for this internship.");
        }

        Application application = Application.builder()
                .student(student)
                .job(job)
                .coverLetter(coverLetter)
                .status(Application.ApplicationStatus.APPLIED)
                .build();

        Application saved = applicationRepository.save(application);
        emailService.sendApplicationReceivedEmail(student.getEmail(), student.getName(), job.getTitle());
        return saved;
    }

    public List<Application> getApplicationsByStudent(User student) {
        return applicationRepository.findByStudent(student);
    }

    public List<Application> getApplicationsByJob(Job job) {
        return applicationRepository.findByJob(job);
    }

    public List<Application> getApplicationsByEmployer(User employer) {
        return applicationRepository.findByJobEmployer(employer);
    }

    public void updateApplicationStatus(Long applicationId, Application.ApplicationStatus newStatus) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        application.setStatus(newStatus);
        applicationRepository.save(application);

        // Create in-app notification
        String notifMessage = switch (newStatus) {
            case SHORTLISTED -> "🎉 Congratulations! You've been shortlisted for '" + application.getJob().getTitle() + "'";
            case REJECTED -> "Your application for '" + application.getJob().getTitle() + "' was not selected.";
            case UNDER_REVIEW -> "Your application for '" + application.getJob().getTitle() + "' is under review.";
            default -> "Your application status was updated.";
        };

        Notification notification = Notification.builder()
                .user(application.getStudent())
                .message(notifMessage)
                .status(Notification.NotificationStatus.UNREAD)
                .build();
        notificationRepository.save(notification);

        // Send email
        emailService.sendApplicationStatusEmail(
                application.getStudent().getEmail(),
                application.getStudent().getName(),
                application.getJob().getTitle(),
                newStatus.name()
        );
    }

    public boolean hasApplied(User student, Job job) {
        return applicationRepository.existsByStudentAndJob(student, job);
    }

    public long countByStudent(User student) {
        return applicationRepository.countByStudent(student);
    }

    public long countByStudentAndStatus(User student, Application.ApplicationStatus status) {
        return applicationRepository.countByStudentAndStatus(student, status);
    }

    public long countByEmployer(User employer) {
        return applicationRepository.countByEmployer(employer);
    }

    public long countAll() {
        return applicationRepository.count();
    }

    public Optional<Application> findById(Long id) {
        return applicationRepository.findById(id);
    }

    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }
}
