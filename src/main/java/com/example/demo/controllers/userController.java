package com.example.demo.controllers;

import com.example.demo.models.UserModel;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/user")
public class userController {
    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwt;

    public userController(UserService userService, UserRepository userRepository,
                          PasswordEncoder passwordEncoder, JwtUtil jwt) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwt = jwt;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserModel userModel){
        if(userModel.getPassword().length() < 8)
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Password must be minimum 8 characters long"));
       if(userModel.getUsername().length() < 5)
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Username must be minimum 5 characters long"));
        try {
            UserModel response = userService.createUser(userModel);
            return ResponseEntity.ok().body(Collections.singletonMap("message", "User created Successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "User already exists"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Collections.singletonMap("error", "User creation failed due to server error"));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> userLogin(@Valid @RequestBody UserModel userModel){
        Optional <UserModel> optionalUser = userRepository.findByUsername(userModel.getUsername());
        if(optionalUser.isEmpty())
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "User not found"));
        UserModel user = optionalUser.get();
        if(passwordEncoder.matches(userModel.getPassword(), user.getPassword())){
            String token = jwt.generateToken(user.getId(), user.getUsername(), List.of("ROLE_USER"));
            return ResponseEntity.ok().body(Collections.singletonMap("token", token));
        }
        return ResponseEntity.badRequest().body(Collections.singletonMap("error", "Incorrect password"));
    }
}
