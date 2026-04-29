package com.example.meeting.web;

import com.example.meeting.entity.User;
import com.example.meeting.repo.UserRepository;
import com.example.meeting.security.JwtUtil;
import lombok.Data;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepo, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    @Data
    public static class AuthRequest {
        private String username;
        private String password;
        private String displayName;
    }

    @PostMapping("/register")
    public ApiResponse<?> register(@RequestBody AuthRequest req) {
        if (req.getUsername() == null || req.getPassword() == null
                || req.getUsername().isBlank() || req.getPassword().length() < 6) {
            throw new IllegalArgumentException("用户名不能为空，密码至少 6 位");
        }
        if (userRepo.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("用户名已存在");
        }
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(encoder.encode(req.getPassword()));
        u.setDisplayName(req.getDisplayName() == null ? req.getUsername() : req.getDisplayName());
        userRepo.save(u);
        return ApiResponse.ok("注册成功");
    }

    @PostMapping("/login")
    public ApiResponse<?> login(@RequestBody AuthRequest req) {
        User u = userRepo.findByUsername(req.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));
        if (!encoder.matches(req.getPassword(), u.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        String token = jwtUtil.generate(u.getId(), u.getUsername());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", u.getId());
        data.put("username", u.getUsername());
        data.put("displayName", u.getDisplayName());
        return ApiResponse.ok(data);
    }
}
