package com.tech.demo.service;

import com.tech.demo.model.Task;
import com.tech.demo.model.TaskAttachment;
import com.tech.demo.model.User;
import com.tech.demo.repository.TaskAttachmentRepository;
import com.tech.demo.repository.TaskRepository;
import com.tech.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import jakarta.persistence.EntityNotFoundException;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    private final TaskAttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public FileStorageService(TaskAttachmentRepository attachmentRepository,
                            TaskRepository taskRepository,
                            UserRepository userRepository) {
        this.attachmentRepository = attachmentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public TaskAttachment storeFile(MultipartFile file, Long taskId, Long uploadedBy) {
        try {
            // Create directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDir, "tasks", taskId.toString());
            Files.createDirectories(uploadPath);

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                throw new IllegalArgumentException("Filename cannot be null");
            }
            
            String extension = "";
            int dotIndex = originalFilename.lastIndexOf('.');
            if (dotIndex > 0) {
                extension = originalFilename.substring(dotIndex);
            }
            
            String uniqueFilename = UUID.randomUUID().toString() + extension;
            
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath);

            // Save attachment record
            Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task not found"));
            User user = userRepository.findById(uploadedBy)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

            TaskAttachment attachment = new TaskAttachment();
            attachment.setFileName(originalFilename);
            attachment.setFilePath(filePath.toString());
            attachment.setContentType(file.getContentType());
            attachment.setFileSize(file.getSize());
            attachment.setTask(task);
            attachment.setUploadedBy(user);
            attachment.setUploadedAt(LocalDateTime.now());

            return attachmentRepository.save(attachment);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    public Resource loadFileAsResource(Long attachmentId) {
        TaskAttachment attachment = attachmentRepository.findById(attachmentId)
            .orElseThrow(() -> new EntityNotFoundException("Attachment not found"));
        
        try {
            Path filePath = Paths.get(attachment.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("File not found: " + attachment.getFileName());
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("File not found: " + attachment.getFileName(), e);
        }
    }

    public void deleteFile(Long attachmentId) {
        TaskAttachment attachment = attachmentRepository.findById(attachmentId)
            .orElseThrow(() -> new EntityNotFoundException("Attachment not found"));
        
        try {
            // Delete physical file
            Path filePath = Paths.get(attachment.getFilePath());
            Files.deleteIfExists(filePath);
            
            // Delete database record
            attachmentRepository.delete(attachment);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file", e);
        }
    }

    public boolean isValidFileType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null) return false;
        
        // Allow common file types
        return contentType.startsWith("image/") ||
               contentType.startsWith("text/") ||
               contentType.equals("application/pdf") ||
               contentType.equals("application/msword") ||
               contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document") ||
               contentType.equals("application/vnd.ms-excel") ||
               contentType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") ||
               contentType.equals("application/vnd.ms-powerpoint") ||
               contentType.equals("application/vnd.openxmlformats-officedocument.presentationml.presentation");
    }

    public boolean isFileSizeValid(MultipartFile file) {
        final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
        return file.getSize() <= MAX_FILE_SIZE;
    }
}
