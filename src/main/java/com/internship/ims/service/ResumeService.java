package com.internship.ims.service;

import com.internship.ims.entity.Resume;
import com.internship.ims.entity.User;
import com.internship.ims.repository.ResumeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class ResumeService {

    private final ResumeRepository resumeRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public ResumeService(ResumeRepository resumeRepository) {
        this.resumeRepository = resumeRepository;
    }

    public Resume uploadResume(User user, MultipartFile file) throws IOException {
        // Validate file type
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || (!originalFilename.endsWith(".pdf") && !originalFilename.endsWith(".doc") && !originalFilename.endsWith(".docx"))) {
            throw new IllegalArgumentException("Only PDF, DOC, DOCX files are allowed.");
        }

        // Create directory if not exists
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Save file
        String filename = UUID.randomUUID() + "_" + originalFilename;
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Save or update in DB
        Optional<Resume> existing = resumeRepository.findByUser(user);
        Resume resume;
        if (existing.isPresent()) {
            // Delete old file
            try {
                Files.deleteIfExists(Paths.get(existing.get().getFilePath()));
            } catch (IOException ignored) {}
            resume = existing.get();
            resume.setFilePath(filePath.toString());
            resume.setFileName(originalFilename);
        } else {
            resume = Resume.builder()
                    .user(user)
                    .filePath(filePath.toString())
                    .fileName(originalFilename)
                    .build();
        }

        return resumeRepository.save(resume);
    }

    public Optional<Resume> getResumeByUser(User user) {
        return resumeRepository.findByUser(user);
    }
}
