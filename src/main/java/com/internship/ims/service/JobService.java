package com.internship.ims.service;

import com.internship.ims.dto.JobSearchDto;
import com.internship.ims.entity.Job;
import com.internship.ims.entity.User;
import com.internship.ims.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public Job createJob(Job job) {
        return jobRepository.save(job);
    }

    public Job updateJob(Job job) {
        return jobRepository.save(job);
    }

    public void deleteJob(Long jobId) {
        jobRepository.findById(jobId).ifPresent(job -> {
            job.setActive(false);
            jobRepository.save(job);
        });
    }

    public Optional<Job> findById(Long id) {
        return jobRepository.findById(id);
    }

    public List<Job> getAllActiveJobs() {
        return jobRepository.findByActiveTrue();
    }

    public List<Job> getJobsByEmployer(User employer) {
        return jobRepository.findByEmployerAndActiveTrue(employer);
    }

    public List<Job> searchJobs(JobSearchDto searchDto) {
        return jobRepository.searchJobs(
                searchDto.getLocation(),
                searchDto.getType(),
                searchDto.getMinStipend(),
                searchDto.getMaxStipend(),
                searchDto.getSkills(),
                searchDto.getDuration(),
                searchDto.getKeyword()
        );
    }

    public long countActiveJobs() {
        return jobRepository.countActiveJobs();
    }

    public long countJobsByEmployer(User employer) {
        return jobRepository.countByEmployerAndActiveTrue(employer);
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }
}
