package com.internship.ims.controller;

import com.internship.ims.entity.Application;
import com.internship.ims.entity.Job;
import com.internship.ims.entity.User;
import com.internship.ims.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/employer")
public class EmployerController {

    private final UserService userService;
    private final JobService jobService;
    private final ApplicationService applicationService;
    private final NotificationService notificationService;

    public EmployerController(UserService userService, JobService jobService,
                               ApplicationService applicationService,
                               NotificationService notificationService) {
        this.userService = userService;
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.notificationService = notificationService;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User employer = getCurrentUser(userDetails);
        model.addAttribute("employer", employer);
        model.addAttribute("totalJobs", jobService.countJobsByEmployer(employer));
        model.addAttribute("totalApplicants", applicationService.countByEmployer(employer));
        model.addAttribute("recentJobs", jobService.getJobsByEmployer(employer));
        model.addAttribute("recentApplications", applicationService.getApplicationsByEmployer(employer));
        return "employer/dashboard";
    }

    @GetMapping("/jobs")
    public String myJobs(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User employer = getCurrentUser(userDetails);
        model.addAttribute("jobs", jobService.getJobsByEmployer(employer));
        return "employer/jobs";
    }

    @GetMapping("/jobs/new")
    public String newJobForm(Model model) {
        model.addAttribute("job", new Job());
        model.addAttribute("jobTypes", Job.JobType.values());
        return "employer/job-form";
    }

    @PostMapping("/jobs/save")
    public String saveJob(@AuthenticationPrincipal UserDetails userDetails,
                           @RequestParam String title,
                           @RequestParam String description,
                           @RequestParam String skills,
                           @RequestParam Double stipend,
                           @RequestParam String duration,
                           @RequestParam String location,
                           @RequestParam Job.JobType type,
                           RedirectAttributes redirectAttributes) {
        User employer = getCurrentUser(userDetails);
        Job job = Job.builder()
                .title(title)
                .description(description)
                .skills(skills)
                .stipend(stipend)
                .duration(duration)
                .location(location)
                .type(type)
                .employer(employer)
                .active(true)
                .build();
        jobService.createJob(job);
        redirectAttributes.addFlashAttribute("success", "Internship posted successfully!");
        return "redirect:/employer/jobs";
    }

    @GetMapping("/jobs/{id}/edit")
    public String editJobForm(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model) {
        User employer = getCurrentUser(userDetails);
        Job job = jobService.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            return "redirect:/employer/jobs";
        }
        model.addAttribute("job", job);
        model.addAttribute("jobTypes", Job.JobType.values());
        return "employer/job-edit";
    }

    @PostMapping("/jobs/{id}/update")
    public String updateJob(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails userDetails,
                             @RequestParam String title,
                             @RequestParam String description,
                             @RequestParam String skills,
                             @RequestParam Double stipend,
                             @RequestParam String duration,
                             @RequestParam String location,
                             @RequestParam Job.JobType type,
                             RedirectAttributes redirectAttributes) {
        User employer = getCurrentUser(userDetails);
        Job job = jobService.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            return "redirect:/employer/jobs";
        }
        job.setTitle(title);
        job.setDescription(description);
        job.setSkills(skills);
        job.setStipend(stipend);
        job.setDuration(duration);
        job.setLocation(location);
        job.setType(type);
        jobService.updateJob(job);
        redirectAttributes.addFlashAttribute("success", "Internship updated successfully!");
        return "redirect:/employer/jobs";
    }

    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes redirectAttributes) {
        User employer = getCurrentUser(userDetails);
        Job job = jobService.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        if (job.getEmployer().getId().equals(employer.getId())) {
            jobService.deleteJob(id);
            redirectAttributes.addFlashAttribute("success", "Internship deleted.");
        }
        return "redirect:/employer/jobs";
    }

    @GetMapping("/jobs/{id}/applicants")
    public String viewApplicants(@PathVariable Long id,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  Model model) {
        User employer = getCurrentUser(userDetails);
        Job job = jobService.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            return "redirect:/employer/jobs";
        }
        List<Application> applications = applicationService.getApplicationsByJob(job);
        model.addAttribute("job", job);
        model.addAttribute("applications", applications);
        model.addAttribute("statuses", Application.ApplicationStatus.values());
        return "employer/applicants";
    }

    @PostMapping("/applications/{id}/status")
    public String updateApplicationStatus(@PathVariable Long id,
                                           @RequestParam Application.ApplicationStatus status,
                                           @RequestParam(required = false) Long jobId,
                                           RedirectAttributes redirectAttributes) {
        applicationService.updateApplicationStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Application status updated to: " + status);
        return "redirect:/employer/jobs/" + jobId + "/applicants";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User employer = getCurrentUser(userDetails);
        model.addAttribute("employer", employer);
        return "employer/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam String name,
                                 @RequestParam String companyName,
                                 @RequestParam String companyWebsite,
                                 @RequestParam String phone,
                                 RedirectAttributes redirectAttributes) {
        User employer = getCurrentUser(userDetails);
        employer.setName(name);
        employer.setCompanyName(companyName);
        employer.setCompanyWebsite(companyWebsite);
        employer.setPhone(phone);
        userService.updateProfile(employer);
        redirectAttributes.addFlashAttribute("success", "Profile updated!");
        return "redirect:/employer/profile";
    }
}
