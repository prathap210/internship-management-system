package com.internship.ims.controller;

import com.internship.ims.dto.JobSearchDto;
import com.internship.ims.entity.*;
import com.internship.ims.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final UserService userService;
    private final JobService jobService;
    private final ApplicationService applicationService;
    private final ResumeService resumeService;
    private final NotificationService notificationService;
    private final BookmarkService bookmarkService;

    public StudentController(UserService userService, JobService jobService,
                              ApplicationService applicationService, ResumeService resumeService,
                              NotificationService notificationService, BookmarkService bookmarkService) {
        this.userService = userService;
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.resumeService = resumeService;
        this.notificationService = notificationService;
        this.bookmarkService = bookmarkService;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = getCurrentUser(userDetails);
        model.addAttribute("student", student);
        model.addAttribute("totalApplications", applicationService.countByStudent(student));
        model.addAttribute("shortlisted", applicationService.countByStudentAndStatus(student, Application.ApplicationStatus.SHORTLISTED));
        model.addAttribute("rejected", applicationService.countByStudentAndStatus(student, Application.ApplicationStatus.REJECTED));
        model.addAttribute("applied", applicationService.countByStudentAndStatus(student, Application.ApplicationStatus.APPLIED));
        model.addAttribute("recentApplications", applicationService.getApplicationsByStudent(student));
        model.addAttribute("unreadCount", notificationService.countUnread(student));
        model.addAttribute("resume", resumeService.getResumeByUser(student).orElse(null));
        return "student/dashboard";
    }

    @GetMapping("/jobs")
    public String browseJobs(@AuthenticationPrincipal UserDetails userDetails,
                              @ModelAttribute JobSearchDto searchDto,
                              Model model) {
        User student = getCurrentUser(userDetails);
        List<Job> jobs;
        if (isSearchEmpty(searchDto)) {
            jobs = jobService.getAllActiveJobs();
        } else {
            jobs = jobService.searchJobs(searchDto);
        }
        model.addAttribute("jobs", jobs);
        model.addAttribute("searchDto", searchDto);
        model.addAttribute("unreadCount", notificationService.countUnread(student));
        model.addAttribute("jobTypes", Job.JobType.values());
        return "student/jobs";
    }

    @GetMapping("/jobs/{id}")
    public String viewJob(@PathVariable Long id,
                          @AuthenticationPrincipal UserDetails userDetails,
                          Model model) {
        User student = getCurrentUser(userDetails);
        Job job = jobService.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        boolean hasApplied = applicationService.hasApplied(student, job);
        boolean isBookmarked = bookmarkService.isBookmarked(student, job);
        model.addAttribute("job", job);
        model.addAttribute("hasApplied", hasApplied);
        model.addAttribute("isBookmarked", isBookmarked);
        model.addAttribute("unreadCount", notificationService.countUnread(student));
        return "student/job-detail";
    }

    @PostMapping("/jobs/{id}/apply")
    public String applyForJob(@PathVariable Long id,
                               @RequestParam(required = false) String coverLetter,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        User student = getCurrentUser(userDetails);
        Job job = jobService.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        try {
            applicationService.applyForJob(student, job, coverLetter);
            redirectAttributes.addFlashAttribute("success", "Application submitted successfully!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/applications";
    }

    @GetMapping("/applications")
    public String myApplications(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = getCurrentUser(userDetails);
        model.addAttribute("applications", applicationService.getApplicationsByStudent(student));
        model.addAttribute("unreadCount", notificationService.countUnread(student));
        return "student/applications";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = getCurrentUser(userDetails);
        model.addAttribute("student", student);
        model.addAttribute("resume", resumeService.getResumeByUser(student).orElse(null));
        model.addAttribute("unreadCount", notificationService.countUnread(student));
        return "student/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam String name,
                                 @RequestParam String phone,
                                 @RequestParam String portfolioLink,
                                 RedirectAttributes redirectAttributes) {
        User student = getCurrentUser(userDetails);
        student.setName(name);
        student.setPhone(phone);
        student.setPortfolioLink(portfolioLink);
        userService.updateProfile(student);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        return "redirect:/student/profile";
    }

    @PostMapping("/resume/upload")
    public String uploadResume(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam("file") MultipartFile file,
                                RedirectAttributes redirectAttributes) {
        User student = getCurrentUser(userDetails);
        try {
            resumeService.uploadResume(student, file);
            redirectAttributes.addFlashAttribute("success", "Resume uploaded successfully!");
        } catch (IOException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Upload failed: " + e.getMessage());
        }
        return "redirect:/student/profile";
    }

    @GetMapping("/bookmarks")
    public String bookmarks(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = getCurrentUser(userDetails);
        model.addAttribute("bookmarks", bookmarkService.getBookmarksByStudent(student));
        model.addAttribute("unreadCount", notificationService.countUnread(student));
        return "student/bookmarks";
    }

    @PostMapping("/jobs/{id}/bookmark")
    public String toggleBookmark(@PathVariable Long id,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  RedirectAttributes redirectAttributes) {
        User student = getCurrentUser(userDetails);
        Job job = jobService.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        boolean added = bookmarkService.toggleBookmark(student, job);
        redirectAttributes.addFlashAttribute("success",
                added ? "Internship bookmarked!" : "Bookmark removed.");
        return "redirect:/student/jobs/" + id;
    }

    @GetMapping("/notifications")
    public String notifications(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = getCurrentUser(userDetails);
        model.addAttribute("notifications", notificationService.getNotificationsForUser(student));
        notificationService.markAllAsRead(student);
        model.addAttribute("unreadCount", 0L);
        return "student/notifications";
    }

    private boolean isSearchEmpty(JobSearchDto dto) {
        return (dto.getKeyword() == null || dto.getKeyword().isBlank()) &&
               (dto.getLocation() == null || dto.getLocation().isBlank()) &&
               dto.getType() == null &&
               dto.getMinStipend() == null &&
               dto.getMaxStipend() == null &&
               (dto.getSkills() == null || dto.getSkills().isBlank()) &&
               (dto.getDuration() == null || dto.getDuration().isBlank());
    }
}
