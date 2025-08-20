package com.dako.forohub.topic.dtos;

import java.time.LocalDateTime;

import com.dako.forohub.course.domain.CourseCategoryEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TopicCreationRequestDto(
    @NotBlank(message = "Title is required") 
    @Size(min = 5, max = 255, message = "Title must be between 5 and 255 characters")
    String title,

    @NotBlank(message = "Message is required") 
    @Size(min = 10, max = 2000, message = "Message must be between 10 and 2000 characters")
    String message,

    @NotNull(message = "Course category is required")
    CourseCategoryEnum category,

    @NotBlank(message = "Course name is required")
    @Size(min = 2, max = 50, message = "Course name must be between 2 and 50 characters")
    String courseName,

    LocalDateTime createdAt
) {
    public LocalDateTime getCreatedAt() {
        return createdAt == null ? LocalDateTime.now() : createdAt;
    }
}
