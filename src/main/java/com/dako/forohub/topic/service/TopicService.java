package com.dako.forohub.topic.service;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dako.forohub.authentication.service.AuthorizationService;
import com.dako.forohub.comment.dtos.CommentDto;
import com.dako.forohub.course.domain.Course;
import com.dako.forohub.course.repository.CourseRepository;
import com.dako.forohub.infra.exceptions.ResourceNotFoundException;
import com.dako.forohub.topic.domain.Topic;
import com.dako.forohub.topic.domain.TopicStatusEnum;
import com.dako.forohub.topic.dtos.TopicCreationRequestDto;
import com.dako.forohub.topic.dtos.TopicDto;
import com.dako.forohub.topic.dtos.TopicUpdateDto;
import com.dako.forohub.topic.repository.TopicRepository;
import com.dako.forohub.user.domain.User;
import com.dako.forohub.user.repositories.UserRepository;

@Service
@Transactional
public class TopicService {

    private final TopicRepository topicRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final AuthorizationService authorizationService;

    public TopicService(TopicRepository topicRepository, UserRepository userRepository,
                       CourseRepository courseRepository, AuthorizationService authorizationService) {
        this.topicRepository = topicRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.authorizationService = authorizationService;
    }

    public void createTopic(TopicCreationRequestDto request) {
        String username = getCurrentUsername();
        User author = findUserByUsername(username);

        Course course = courseRepository.findByNameAndCategory(request.courseName(), request.category())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course not found: " + request.courseName() + " in category: " + request.category()));

        if (topicRepository.existsByTitleAndCourse(request.title(), course)) {
            throw new IllegalArgumentException("A topic with this title already exists in this course");
        }

        Topic topic = Topic.builder()
                .title(request.title())
                .message(request.message())
                .createdAt(request.getCreatedAt() != null ? request.getCreatedAt() : LocalDateTime.now())
                .status(TopicStatusEnum.OPEN)
                .author(author)
                .course(course)
                .build();
        
        topicRepository.save(topic);
    }

    @Transactional(readOnly = true)
    public Page<TopicDto> getTopicsByAuthor(Long authorId, Pageable pageable) {
        if (!userRepository.existsById(authorId)) {
            throw new ResourceNotFoundException("User not found with id: " + authorId);
        }

        Page<Topic> topics = topicRepository.findAllByAuthor_Id(authorId, pageable);
        return topics.map(this::mapToTopicDto);
    }

    @Transactional(readOnly = true)
    public Page<TopicDto> getAllTopics(Pageable pageable) {
        Page<Topic> topics = topicRepository.findAll(pageable);
        return topics.map(this::mapToTopicDto);
    }

    @Transactional(readOnly = true)
    public Page<TopicDto> getMyTopics(Pageable pageable) {
        String username = authorizationService.getAuthenticatedUsername();
        User author = authorizationService.findUserByUsername(username);

        Page<Topic> topics = topicRepository.findAllByAuthor_Id(author.getId(), pageable);
        return topics.map(this::mapToTopicDto);
    }

    @Transactional(readOnly = true)
    public TopicDto getTopicById(Long id) {
        Topic topic = findTopicById(id);
        return mapToTopicDto(topic);
    }

    public void updateTopic(Long id, TopicUpdateDto request) {
        String username = authorizationService.getAuthenticatedUsername();
        User currentUser = authorizationService.findUserByUsername(username);

        Topic topic = findTopicById(id);

        if (!authorizationService.isAuthorizedToUpdate(currentUser, topic.getAuthor().getId())) {
            throw new IllegalArgumentException("You don't have permission to update this topic");
        }

        topic.setTitle(request.title());
        topic.setMessage(request.message());
        topic.setStatus(request.status());
        topic.setUpdatedAt(request.updateAt() != null ? request.updateAt() : LocalDateTime.now());
        
        topicRepository.save(topic);
    }

    public void deleteTopic(Long id) {
        String username = authorizationService.getAuthenticatedUsername();
        User currentUser = authorizationService.findUserByUsername(username);

        Topic topic = findTopicById(id);

        if (!authorizationService.isAuthorizedToUpdate(currentUser, topic.getAuthor().getId())) {
            throw new IllegalArgumentException("You don't have permission to delete this topic");
        }

        topicRepository.deleteById(id);
    }

    private Topic findTopicById(Long id) {
        return topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found with id: " + id));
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

    private TopicDto mapToTopicDto(Topic topic) {
        return new TopicDto(
                topic.getId(),
                topic.getTitle(),
                topic.getMessage(),
                topic.getCreatedAt().toLocalDate(),
                topic.getStatus(),
                topic.getAuthor().getName(),
                topic.getUpdatedAt().toLocalDate(),
                topic.getComments().stream()
                        .map(comment -> new CommentDto(
                                comment.getId(),
                                comment.getMessage(),
                                comment.getAuthor().getName(),
                                topic.getId(),
                                comment.getCreatedAt()))
                        .collect(Collectors.toList()));
    }
}