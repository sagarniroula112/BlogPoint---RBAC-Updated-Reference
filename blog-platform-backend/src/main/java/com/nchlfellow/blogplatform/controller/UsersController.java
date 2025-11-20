package com.nchlfellow.blogplatform.controller;

import com.nchlfellow.blogplatform.model.Users;
import com.nchlfellow.blogplatform.repository.UsersRepository;
import com.nchlfellow.blogplatform.service.JwtService;
import com.nchlfellow.blogplatform.service.MyUserDetailsService;
import com.nchlfellow.blogplatform.service.UsersService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api")
public class UsersController {
    @Autowired
    private MyUserDetailsService myUserDetailsService;
    @Autowired
    private UsersService usersService;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private AuthenticationManager authManager;
    @Autowired
    private UsersRepository usersRepository;

    @GetMapping("/me")
    public ResponseEntity<Users> getCurrentUser(HttpServletRequest request) {
        // Extract the Authorization header
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String token = authHeader.substring(7); // remove "Bearer "
        String email = jwtService.extractUserName(token); // get email from token

        Optional<Users> userOpt = usersRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Users user = userOpt.get();
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Users user) {
        Authentication authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword())
        );

        if (authentication.isAuthenticated()) {
            String accessToken = jwtService.generateToken(user.getEmail(), 20 * 60 * 1000); // 20min
            String refreshToken = jwtService.generateRefreshToken(user.getEmail(), 7 * 24 * 60 * 60 * 1000L); // 7 days

            // Optional: store refreshToken in DB if you want to revoke later

            Map<String, String> tokens = new HashMap<>();
            tokens.put("accessToken", accessToken);
            tokens.put("refreshToken", refreshToken);

            return ResponseEntity.ok(tokens);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Login failed");
        }
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        try {
            String username = jwtService.extractUserName(refreshToken);
            UserDetails userDetails = myUserDetailsService.loadUserByUsername(username);

            if (jwtService.validateToken(refreshToken, userDetails)) {
                String newAccessToken = jwtService.generateToken(username, 20 * 1000); // 3 min
                Map<String, String> tokenMap = new HashMap<>();
                tokenMap.put("accessToken", newAccessToken);
                return ResponseEntity.ok(tokenMap);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users/{id}")
    public ResponseEntity<Users> getUserById(@PathVariable int id) {
        Optional<Users> u = usersService.getUserById(id);
        return ResponseEntity.of(u);
    }

    @PostMapping("/users")
    public ResponseEntity<?> addUser(@RequestBody Users u) {
        u.setPassword(new BCryptPasswordEncoder(12).encode(u.getPassword()));
        usersService.addUser(u);
        return ResponseEntity.ok(u);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deletePost(@PathVariable int id) {
        try {
            usersService.removeUsersById(id);
            return ResponseEntity.status(HttpStatus.OK).body("User with id " + id + " is successfully deleted!");
        } catch (EmptyResultDataAccessException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User with id " + id + " is not deleted!");
        }
    }
}