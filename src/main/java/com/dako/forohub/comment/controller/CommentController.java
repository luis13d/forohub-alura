package com.dako.forohub.comment.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dako.forohub.comment.dtos.CommentDto;
import com.dako.forohub.comment.dtos.CommentRequestCreationDto;
import com.dako.forohub.comment.service.CommentService;
import com.dako.forohub.infra.exceptions.ResourceNotFoundException;
import com.dako.forohub.infra.responses.ApiResponse;
import com.dako.forohub.infra.responses.DataResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/comments")
@Tag(name = "Comments", description = "Endpoints for managing topic comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/topic/{topicId}")
    @Operation(summary = "Create a New Comment", description = "Create a new comment in a topic", 
               security = @SecurityRequirement(name = "bearer-key"))
    public ResponseEntity<ApiResponse> createComment(@PathVariable Long topicId,
                                                     @RequestBody @Valid CommentRequestCreationDto request) {
        try {
            commentService.creationNewComment(topicId, request.message());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse("Comment created successfully", HttpStatus.CREATED.value()));
        } catch (ResourceNotFoundException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (IllegalArgumentException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return buildErrorResponse("An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/topic/{topicId}")
    @Operation(summary = "Get Comments by Topic", description = "Retrieve all comments for a specific topic")
    public ResponseEntity<DataResponse<Page<CommentDto>>> getCommentsByTopic(
            @PathVariable Long topicId,
            @PageableDefault(size = 10, page = 0, sort = "createdAt") Pageable pageable) {
        try {
            Page<CommentDto> comments = commentService.getCommentsByTopic(topicId, pageable);
            return ResponseEntity.ok(new DataResponse<>("Comments retrieved successfully", 
                                                        HttpStatus.OK.value(), comments));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new DataResponse<>(e.getMessage(), HttpStatus.NOT_FOUND.value(), Page.empty()));
        }
    }

    @GetMapping("/mine")
    @Operation(summary = "Get My Comments", description = "Retrieve comments created by the authenticated user", 
               security = @SecurityRequirement(name = "bearer-key"))
    public ResponseEntity<DataResponse<Page<CommentDto>>> getMyComments(
            @PageableDefault(size = 10, page = 0, sort = "createdAt") Pageable pageable) {
        Page<CommentDto> comments = commentService.getMyComments(pageable);
        return ResponseEntity.ok(new DataResponse<>("Comments retrieved successfully", 
                                                    HttpStatus.OK.value(), comments));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a Comment", description = "Delete a comment by its ID", 
               security = @SecurityRequirement(name = "bearer-key"))
    public ResponseEntity<ApiResponse> deleteComment(@PathVariable Long id) {
        try {
            commentService.deleteComment(id);
            return ResponseEntity.ok(new ApiResponse("Comment deleted successfully", HttpStatus.OK.value()));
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