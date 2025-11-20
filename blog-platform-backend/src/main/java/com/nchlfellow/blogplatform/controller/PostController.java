package com.nchlfellow.blogplatform.controller;

import com.nchlfellow.blogplatform.model.Post;
import com.nchlfellow.blogplatform.model.UserPrincipal;
import com.nchlfellow.blogplatform.repository.PostRepository;
import com.nchlfellow.blogplatform.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api")
public class PostController {
    @Autowired
    private PostService postService;
    @Autowired
    private PostRepository postRepository;

    @GetMapping("/posts")
    public ResponseEntity<List<Post>> getAllPosts() {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    @GetMapping("/users/{id}/posts")
    public ResponseEntity<List<Post>> getAllUserPosts(@PathVariable int id) {
//        , Authentication authentication
//        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
//        System.out.println(userPrincipal);

        List<Post> post = postRepository.findByAuthorId(id);
        return ResponseEntity.ok(post);
    }

    @GetMapping("/posts/{id}")
    public ResponseEntity<Post> getPostById(@PathVariable int id) {
        Optional<Post> p = postService.getPostById(id);
        return ResponseEntity.of(p);
    }

    @PostMapping("/posts")
    public ResponseEntity<Post> addPost(@RequestBody Post post, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        post.setAuthor(userPrincipal.getUser());
        postService.addPost(post);
        return ResponseEntity.ok(post);
    }

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<?> deletePost(@PathVariable int id) {
        try {
            postService.removePostById(id);
            return ResponseEntity.status(HttpStatus.OK).body("Post with id " + id + " is successfully deleted!");
        } catch (EmptyResultDataAccessException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Post with id " + id + " is successfully deleted!");
        }
    }
}