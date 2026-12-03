package com.internship.ims.dto;

import com.internship.ims.entity.Job;
import lombok.Data;

@Data
public class JobSearchDto {
    private String keyword;
    private String location;
    private Job.JobType type;
    private Double minStipend;
    private Double maxStipend;
    private String skills;
    private String duration;
}
