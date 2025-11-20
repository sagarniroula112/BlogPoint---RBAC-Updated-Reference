package com.nchlfellow.blogplatform.repository;

import com.nchlfellow.blogplatform.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Integer> {
    Optional<Post> findById(int id);
    void deleteById(int id);
    List<Post> findByAuthorId(int authorId);
}
