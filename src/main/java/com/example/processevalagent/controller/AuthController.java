package com.example.processevalagent.controller;

import com.example.processevalagent.model.User;
import com.example.processevalagent.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String username = request.get("username");
            String password = request.get("password");
            String realName = request.get("realName");
            
            // 验证输入
            if (username == null || username.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "用户名不能为空");
                return response;
            }
            
            if (password == null || password.length() < 6) {
                response.put("success", false);
                response.put("message", "密码长度至少为6位");
                return response;
            }
            
            if (realName == null || realName.trim().isEmpty() || realName.trim().length() < 2) {
                response.put("success", false);
                response.put("message", "请输入真实姓名（至少2个字符）");
                return response;
            }
            
            // 安全检查：真实姓名不能与密码相同
            if (realName.equals(password)) {
                response.put("success", false);
                response.put("message", "真实姓名不能与密码相同");
                return response;
            }
            
            // 检查用户名是否已存在
            Optional<User> existingUser = userRepository.findByUsername(username);
            if (existingUser.isPresent()) {
                response.put("success", false);
                response.put("message", "用户名已存在");
                return response;
            }
            
            // 创建新用户
            User user = new User();
            user.setUsername(username);
            user.setPasswordHash(password); // 简单存储，生产环境应该加密
            user.setRealName(realName.trim());
            user.setRole(com.example.processevalagent.model.enums.Role.STUDENT);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            
            userRepository.save(user);
            
            response.put("success", true);
            response.put("message", "注册成功");
            response.put("user", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "realName", user.getRealName()
            ));
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "注册失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String username = request.get("username");
            String password = request.get("password");
            
            // 查找用户
            Optional<User> userOpt = userRepository.findByUsername(username);
            if (userOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "用户名或密码错误");
                return response;
            }
            
            User user = userOpt.get();
            
            // 验证密码（简单比较，生产环境应该使用加密）
            if (!user.getPasswordHash().equals(password)) {
                response.put("success", false);
                response.put("message", "用户名或密码错误");
                return response;
            }
            
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("user", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "realName", user.getRealName(),
                "role", user.getRole().name()
            ));
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "登录失败: " + e.getMessage());
        }
        
        return response;
    }

    /**
     * 获取所有学生用户（用于快速选择）
     */
    @GetMapping("/students")
    public List<Map<String, Object>> getStudents() {
        List<User> students = userRepository.findByRole(com.example.processevalagent.model.enums.Role.STUDENT);
        
        return students.stream().map(user -> Map.<String, Object>of(
            "id", user.getId(),
            "username", user.getUsername(),
            "realName", user.getRealName()
        )).toList();
    }
}
