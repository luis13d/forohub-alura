package com.dako.forohub.comment.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.dako.forohub.comment.domain.Comment;
import com.dako.forohub.topic.domain.Topic;
import com.dako.forohub.user.domain.User;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    boolean existsByTopicAndMessage(Topic topic, String message);
    Page<Comment> findByTopicOrderByCreatedAtDesc(Topic topic, Pageable pageable);
    Page<Comment> findByAuthorOrderByCreatedAtDesc(User author, Pageable pageable);
}
