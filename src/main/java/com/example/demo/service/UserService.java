package com.example.demo.service;

import com.example.demo.models.UserModel;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserModel createUser(UserModel userModel){
        if(userModel.getUsername() == null || userModel.getPassword() == null){
            throw new IllegalArgumentException("Invalid credentials found");
        } else if (userRepository.findByUsername(userModel.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        userModel.setPassword(passwordEncoder.encode(userModel.getPassword()));
        return userRepository.save(userModel);
    }

    @Transactional(readOnly = true)
    public boolean authenticateUserLogin(UserModel userModel){
        return userRepository.findByUsername(userModel.getUsername())
                .map(user -> passwordEncoder.matches(userModel.getPassword(), user.getPassword()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public UserDetails getUserFromUsername(String username){
        UserModel user =  userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }

}
