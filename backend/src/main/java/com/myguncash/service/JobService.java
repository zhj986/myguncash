package com.myguncash.service;

import com.myguncash.entity.Job;
import com.myguncash.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {
    private final JobRepository jobRepository;

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
    }

    @Transactional
    public Job createJob(Job job) {
        return jobRepository.save(job);
    }

    @Transactional
    public Job updateJob(Long id, Job job) {
        Job existing = getJobById(id);
        existing.setName(job.getName());
        existing.setCode(job.getCode());
        existing.setDescription(job.getDescription());
        existing.setIsActive(job.getIsActive());
        return jobRepository.save(existing);
    }

    @Transactional
    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }
}

