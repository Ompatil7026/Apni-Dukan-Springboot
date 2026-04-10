package com.store.Apni_Dukan.controller;

import com.store.Apni_Dukan.dto.AuthRequest;
import com.store.Apni_Dukan.dto.AuthResponse;
import com.store.Apni_Dukan.dto.LoginRequest;
import com.store.Apni_Dukan.dto.RegisterRequest;
import com.store.Apni_Dukan.entity.User;
import com.store.Apni_Dukan.repository.UserRepository;
import com.store.Apni_Dukan.security.JwtService;
//import com.store.Apni_Dukan.security.JwtTokenProvider;
import com.store.Apni_Dukan.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

//    @Autowired
//    private UserService userService;
//    @Autowired
//    private JwtTokenProvider jwtTokenProvider;
//
//    @PostMapping("/register")
//    public ResponseEntity<?> registerUser(@RequestBody User user) {
//        return ResponseEntity.ok(userService.register(user));
//    }
//
//    @PostMapping("/login")
//    public ResponseEntity<?> authenticate(@RequestBody AuthRequest authRequest) {
//        String token = userService.login(authRequest.getUsername(), authRequest.getPassword());
//        return ResponseEntity.ok(new AuthResponse(token));
//    }


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if(userRepository.existsByUsername(req.getUsername()))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Username taken.");
        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(req.getRole()); // Accepts "USER" or "ADMIN"
        userRepository.save(user);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
        // Generate JWT containing role
        String token = jwtService.generateToken(user);
        Map<String, Object> body = new HashMap<>();
        body.put("token", token);
        body.put("role", user.getRole());
        return ResponseEntity.ok(body);
    }


}
