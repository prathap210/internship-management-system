package com.internship.ims.controller;

import com.internship.ims.entity.User;
import com.internship.ims.entity.Application;
import com.internship.ims.service.ApplicationService;
import com.internship.ims.service.JobService;
import com.internship.ims.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final JobService jobService;
    private final ApplicationService applicationService;

    public AdminController(UserService userService, JobService jobService,
                           ApplicationService applicationService) {
        this.userService = userService;
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.countAll());
        model.addAttribute("totalStudents", userService.countStudents());
        model.addAttribute("totalEmployers", userService.countEmployers());
        model.addAttribute("totalJobs", jobService.countActiveJobs());
        model.addAttribute("totalApplications", applicationService.countAll());
        model.addAttribute("recentUsers", userService.getAllUsers());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String allUsers(Model model) {
        model.addAttribute("students", userService.getAllStudents());
        model.addAttribute("employers", userService.getAllEmployers());
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.toggleUserStatus(id);
        redirectAttributes.addFlashAttribute("success", "User status updated.");
        return "redirect:/admin/users";
    }

    @GetMapping("/jobs")
    public String allJobs(Model model) {
        model.addAttribute("jobs", jobService.getAllJobs());
        return "admin/jobs";
    }

    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        jobService.deleteJob(id);
        redirectAttributes.addFlashAttribute("success", "Job removed.");
        return "redirect:/admin/jobs";
    }

    @GetMapping("/applications")
    public String allApplications(Model model) {
        model.addAttribute("applications", applicationService.getAllApplications());
        return "admin/applications";
    }

    @PostMapping("/applications/{id}/status")
    public String updateApplicationStatus(@PathVariable Long id,
                                          @RequestParam String status,
                                          RedirectAttributes redirectAttributes) {
        try {
            applicationService.updateApplicationStatus(id, Application.ApplicationStatus.valueOf(status));
            redirectAttributes.addFlashAttribute("success", "Application status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update status: " + e.getMessage());
        }
        return "redirect:/admin/applications";
    }

    // Convenience GET endpoint for quick admin actions (redirects back).
    @GetMapping("/applications/{id}/status/{status}")
    public String updateApplicationStatusGet(@PathVariable Long id,
                                             @PathVariable String status,
                                             RedirectAttributes redirectAttributes) {
        try {
            applicationService.updateApplicationStatus(id, Application.ApplicationStatus.valueOf(status));
            redirectAttributes.addFlashAttribute("success", "Application status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update status: " + e.getMessage());
        }
        return "redirect:/admin/applications";
    }
}
