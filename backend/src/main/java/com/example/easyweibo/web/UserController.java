package com.example.easyweibo.web;

import com.example.easyweibo.web.UserMapper.LikeMapper;
import com.example.easyweibo.web.UserService.FileUploadService;
import com.example.easyweibo.web.UserService.UserService;

import com.example.easyweibo.web.Utils.JwtUtil;
import com.example.easyweibo.web.entity.Like;
import com.example.easyweibo.web.entity.User;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private FileUploadService fileUploadService;

    @Autowired
    private LikeMapper likeMapper;

    @RequestMapping(value = "/login",method = {RequestMethod.POST,RequestMethod.GET})
    public Map<String, Object> login(@RequestParam String username, @RequestParam String password){
        Map<String, Object> result = new HashMap<>();

        if(username != null && password != null && userService.query(username, password)){
            User user = userService.getByUsername(username);

            String token = JwtUtil.generateToken(user.getId(), user.getUsername());

            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("username", user.getUsername());
            userData.put("nickname", user.getNickname());
            userData.put("avatar", user.getAvatar());
            userData.put("phone", user.getPhone());

            result.put("success", true);
            result.put("data", userData);
            result.put("token", token);
            result.put("message", "登录成功");
        } else {
            result.put("success", false);
            result.put("data", null);
            result.put("message", "用户名或密码错误");
        }

        return result;
    }

// ... existing code ...

    @PostMapping("/register")
    public Map<String, Object> register(@RequestParam String username,
                                        @RequestParam String nickname,
                                        @RequestParam String password,
                                        @RequestParam(required = false) MultipartFile avatar){
        Map<String, Object> result = new HashMap<>();

        User existUser = userService.getByUsername(username);
        if(existUser != null) {
            result.put("success", false);
            result.put("message", "用户名已存在");
            return result;
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setNickname(nickname != null && !nickname.trim().isEmpty() ? nickname : username);
        newUser.setPassword(password);

        try {
            if (avatar != null && !avatar.isEmpty()) {
                String avatarPath = fileUploadService.uploadAvatar(avatar);
                newUser.setAvatar(avatarPath);
            } else {
                newUser.setAvatar("/uploads/avatar/default.jpg");
            }

            boolean success = userService.save(newUser);

            if(success) {
                User savedUser = userService.getByUsername(username);

                String token = JwtUtil.generateToken(savedUser.getId(), savedUser.getUsername());

                Map<String, Object> data = new HashMap<>();
                data.put("id", savedUser.getId());
                data.put("username", savedUser.getUsername());
                data.put("nickname", savedUser.getNickname());
                data.put("avatar", savedUser.getAvatar());

                result.put("success", true);
                result.put("message", "注册成功");
                result.put("data", data);
                result.put("token", token);
            } else {
                result.put("success", false);
                result.put("message", "注册失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "注册失败: " + e.getMessage());
        }

        return result;
    }

    @PostMapping("/updateAvatar")
    public ResponseEntity<Map<String, Object>> updateAvatar(
            @RequestParam("avatar") MultipartFile avatarFile,
            HttpServletRequest request) {

        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = (Long) request.getAttribute("userId");
            String username = (String) request.getAttribute("username");

            if (userId == null || username == null) {
                response.put("success", false);
                response.put("message", "未授权访问");
                return ResponseEntity.status(401).body(response);
            }

            if (avatarFile.isEmpty()) {
                response.put("success", false);
                response.put("message", "头像文件不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            String avatarUrl = userService.updateAvatar(username, avatarFile);

            Map<String, Object> data = new HashMap<>();
            data.put("avatar", avatarUrl);

            response.put("success", true);
            response.put("message", "头像更新成功");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "头像更新失败：" + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

// ... existing code ...

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(
            @RequestParam("oldPassword") String oldPassword,
            @RequestParam("newPassword") String newPassword,
            HttpServletRequest request) {

        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = (Long) request.getAttribute("userId");
            String username = (String) request.getAttribute("username");

            if (userId == null || username == null) {
                response.put("success", false);
                response.put("message", "未授权访问");
                return ResponseEntity.status(401).body(response);
            }

            if (oldPassword == null || oldPassword.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "旧密码不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (newPassword == null || newPassword.length() < 6) {
                response.put("success", false);
                response.put("message", "新密码长度至少6位");
                return ResponseEntity.badRequest().body(response);
            }

            User user = userService.getByUsername(username);
            if (user == null) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.badRequest().body(response);
            }

            if (!user.getPassword().equals(oldPassword)) {
                response.put("success", false);
                response.put("message", "旧密码错误");
                return ResponseEntity.badRequest().body(response);
            }

            boolean success = userService.resetPassword(user.getPhone(), newPassword);

            if (success) {
                response.put("success", true);
                response.put("message", "密码修改成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "密码修改失败");
                return ResponseEntity.status(500).body(response);
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "操作失败：" + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping("/like")
    public ResponseEntity<Map<String, Object>> likePost(
            @RequestParam("postId") Long postId,
            HttpServletRequest request) {

        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                response.put("success", false);
                response.put("message", "未授权访问");
                return ResponseEntity.status(401).body(response);
            }

            Like existingLike = likeMapper.selectByUserIdAndTargetId(userId, postId);

            if (existingLike != null) {
                likeMapper.deleteByUserIdAndTargetId(userId, postId);
                response.put("success", true);
                response.put("message", "取消点赞成功");
                return ResponseEntity.ok(response);
            } else {
                Like newLike = new Like();
                newLike.setUserId(userId);
                newLike.setTargetId(postId);
                newLike.setTargetType("POST");
                newLike.setIsLike(true);
                newLike.setCreateTime(new Date());

                int result = likeMapper.insertLike(newLike);

                if (result > 0) {
                    response.put("success", true);
                    response.put("message", "点赞成功");
                    return ResponseEntity.ok(response);
                } else {
                    response.put("success", false);
                    response.put("message", "点赞失败");
                    return ResponseEntity.status(500).body(response);
                }
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "操作失败：" + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/has-liked")
    public ResponseEntity<Map<String, Object>> hasLiked(
            @RequestParam("targetId") Long targetId,
            HttpServletRequest request) {

        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = (Long) request.getAttribute("userId");

            if (userId == null) {
                response.put("success", false);
                response.put("message", "未授权访问");
                return ResponseEntity.status(401).body(response);
            }

            int count = likeMapper.hasLiked(userId, targetId);
            response.put("success", true);
            response.put("data", Map.of("hasLiked", count > 0));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "操作失败：" + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = (Long) request.getAttribute("userId");
            String username = (String) request.getAttribute("username");

            if (userId == null || username == null) {
                response.put("success", false);
                response.put("message", "未授权访问");
                return ResponseEntity.status(401).body(response);
            }

            User user = userService.getByUsername(username);
            if (user == null) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.badRequest().body(response);
            }

            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("username", user.getUsername());
            userData.put("nickname", user.getNickname());
            userData.put("avatar", user.getAvatar());
            userData.put("phone", user.getPhone());

            response.put("success", true);
            response.put("data", userData);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "操作失败：" + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}