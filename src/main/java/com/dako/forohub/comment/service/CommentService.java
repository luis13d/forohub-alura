package com.dako.forohub.comment.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dako.forohub.authentication.service.AuthorizationService;
import com.dako.forohub.comment.domain.Comment;
import com.dako.forohub.comment.dtos.CommentDto;
import com.dako.forohub.comment.repository.CommentRepository;
import com.dako.forohub.infra.exceptions.ResourceNotFoundException;
import com.dako.forohub.topic.domain.Topic;
import com.dako.forohub.topic.repository.TopicRepository;
import com.dako.forohub.user.domain.User;
import com.dako.forohub.user.repositories.UserRepository;

@Service
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final TopicRepository topicRepository;
    private final AuthorizationService authorizationService;

    public CommentService(CommentRepository commentRepository, UserRepository userRepository,
                         TopicRepository topicRepository, AuthorizationService authorizationService) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.topicRepository = topicRepository;
        this.authorizationService = authorizationService;
    }

    public void creationNewComment(Long topicId, String message) {
        String username = getCurrentUsername();
        User author = findUserByUsername(username);
        Topic topic = findTopicById(topicId);

        if (commentRepository.existsByTopicAndMessage(topic, message)) {
            throw new IllegalArgumentException("A comment with this message already exists in this topic");
        }

        Comment comment = Comment.builder()
                .author(author)
                .message(message)
                .topic(topic)
                .build();

        commentRepository.save(comment);
    }

    @Transactional(readOnly = true)
    public Page<CommentDto> getCommentsByTopic(Long topicId, Pageable pageable) {
        Topic topic = findTopicById(topicId);
        Page<Comment> comments = commentRepository.findByTopicOrderByCreatedAtDesc(topic, pageable);
        return comments.map(this::mapToCommentDto);
    }

    @Transactional(readOnly = true)
    public Page<CommentDto> getMyComments(Pageable pageable) {
        String username = authorizationService.getAuthenticatedUsername();
        User author = authorizationService.findUserByUsername(username);
        
        Page<Comment> comments = commentRepository.findByAuthorOrderByCreatedAtDesc(author, pageable);
        return comments.map(this::mapToCommentDto);
    }

    public void deleteComment(Long id) {
        Comment comment = findCommentById(id);
        String username = authorizationService.getAuthenticatedUsername();
        User currentUser = authorizationService.findUserByUsername(username);

        if (!authorizationService.isAuthorizedToUpdate(currentUser, comment.getAuthor().getId())) {
            throw new IllegalArgumentException("You don't have permission to delete this comment");
        }

        commentRepository.deleteById(id);
    }

    private Comment findCommentById(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + id));
    }

    private Topic findTopicById(Long topicId) {
        return topicRepository.findById(topicId)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found with id: " + topicId));
    }

    private User findUserByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found: " + username);
        }
        return user;
    }

    private String getCurrentUsername() {
        return ((UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal())
                .getUsername();
    }

    private CommentDto mapToCommentDto(Comment comment) {
        return new CommentDto(
                comment.getId(),
                comment.getMessage(),
                comment.getAuthor().getName(),
                comment.getTopic().getId(),
                comment.getCreatedAt()
        );
    }
}
