package com.nchlfellow.blogplatform.service;

import com.nchlfellow.blogplatform.model.Post;
import com.nchlfellow.blogplatform.repository.PostRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PostService {
    private final PostRepository postRepo;

    public PostService(PostRepository postRepo) {
        this.postRepo = postRepo;
    }

    public Optional<Post> getPostById(int id) {
        return postRepo.findById(id);
    }

    public void addPost(Post p) {
        postRepo.save(p);
    }

    public void removePostById(int id) {
        postRepo.deleteById(id);
    }

    public List<Post> getAllPosts() {
        return postRepo.findAll();
    }
}
