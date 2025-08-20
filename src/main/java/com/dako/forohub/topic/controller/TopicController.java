package com.dako.forohub.topic.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dako.forohub.infra.exceptions.ResourceNotFoundException;
import com.dako.forohub.infra.responses.ApiResponse;
import com.dako.forohub.infra.responses.DataResponse;
import com.dako.forohub.topic.dtos.TopicCreationRequestDto;
import com.dako.forohub.topic.dtos.TopicDto;
import com.dako.forohub.topic.dtos.TopicUpdateDto;
import com.dako.forohub.topic.service.TopicService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/topics")
@Tag(name = "Topics", description = "Endpoints for managing forum topics")
public class TopicController {

    private final TopicService topicService;

    public TopicController(TopicService topicService) {
        this.topicService = topicService;
    }

    @PostMapping
    @Operation(summary = "Create a New Topic", description = "Create a new topic in the forum", 
               security = @SecurityRequirement(name = "bearer-key"))
    public ResponseEntity<ApiResponse> createTopic(@RequestBody @Valid TopicCreationRequestDto request) {
        try {
            topicService.createTopic(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse("Topic created successfully", HttpStatus.CREATED.value()));
        } catch (ResourceNotFoundException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (IllegalArgumentException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return buildErrorResponse("An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/public/author/{authorId}")
    @Operation(summary = "Get Topics by Author", description = "Retrieve topics created by a specific author")
    public ResponseEntity<DataResponse<Page<TopicDto>>> getTopicsByAuthor(
            @PathVariable Long authorId,
            @PageableDefault(size = 5, page = 0, sort = "createdAt", direction = Direction.DESC) Pageable pageable) {
        Page<TopicDto> topics = topicService.getTopicsByAuthor(authorId, pageable);
        if (topics.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(new DataResponse<>("Topics retrieved successfully", HttpStatus.OK.value(), topics));
    }

    @GetMapping("/public")
    @Operation(summary = "Get All Topics", description = "Retrieve all topics in the forum")
    public ResponseEntity<DataResponse<Page<TopicDto>>> getAllTopics(
            @PageableDefault(size = 10, page = 0, sort = "createdAt", direction = Direction.ASC) Pageable pageable) {
        Page<TopicDto> topics = topicService.getAllTopics(pageable);
        return ResponseEntity.ok(new DataResponse<>("Topics retrieved successfully", HttpStatus.OK.value(), topics));
    }

    @GetMapping("/public/{id}")
    @Operation(summary = "Get Topic by ID", description = "Retrieve a specific topic by its ID")
    public ResponseEntity<DataResponse<TopicDto>> getTopicById(@PathVariable Long id) {
        try {
            TopicDto topic = topicService.getTopicById(id);
            return ResponseEntity.ok(new DataResponse<>("Topic retrieved successfully", HttpStatus.OK.value(), topic));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new DataResponse<>(e.getMessage(), HttpStatus.NOT_FOUND.value(), null));
        }
    }

    @GetMapping("/mine")
    @Operation(summary = "Get My Topics", description = "Retrieve topics created by the authenticated user", 
               security = @SecurityRequirement(name = "bearer-key"))
    public ResponseEntity<DataResponse<Page<TopicDto>>> getMyTopics(
            @PageableDefault(size = 5, page = 0, sort = "createdAt", direction = Direction.DESC) Pageable pageable) {
        try {
            Page<TopicDto> topics = topicService.getMyTopics(pageable);
            if (topics.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(new DataResponse<>("Topics retrieved successfully", HttpStatus.OK.value(), topics));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new DataResponse<>(e.getMessage(), HttpStatus.NOT_FOUND.value(), Page.empty()));
        }
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update a Topic", description = "Update an existing topic", 
               security = @SecurityRequirement(name = "bearer-key"))
    public ResponseEntity<ApiResponse> updateTopic(@PathVariable Long id, 
                                                   @RequestBody @Valid TopicUpdateDto request) {
        try {
            topicService.updateTopic(id, request);
            return ResponseEntity.ok(new ApiResponse("Topic updated successfully", HttpStatus.OK.value()));
        } catch (ResourceNotFoundException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (IllegalArgumentException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return buildErrorResponse("An unexpected error occurred updating the topic", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a Topic", description = "Delete a topic by its ID", 
               security = @SecurityRequirement(name = "bearer-key"))
    public ResponseEntity<ApiResponse> deleteTopic(@PathVariable Long id) {
        try {
            topicService.deleteTopic(id);
            return ResponseEntity.ok(new ApiResponse("Topic deleted successfully", HttpStatus.OK.value()));
        } catch (ResourceNotFoundException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (IllegalArgumentException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        }
    }

    private ResponseEntity<ApiResponse> buildErrorResponse(String message, HttpStatus status) {
        return ResponseEntity.status(status).body(new ApiResponse(message, status.value()));
    }
}