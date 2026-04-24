package com.example.easyweibo.web.UserService;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.easyweibo.web.UserMapper.UserMapper;
import com.example.easyweibo.web.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public boolean query(String username, String password) {
        if(username != null && password != null) {
            User user = userMapper.selectByName(username);
            return user != null && user.getPassword().equals(password);
        }
        return false;
    }

    @Override
    public User getByUsername(String username) {
        return userMapper.selectByName(username);
    }

    @Override
    public User getByPhone(String phone) {
        return userMapper.selectByPhone(phone);
    }

    @Override
    public boolean register(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }

        if (user.getPassword() == null || user.getPassword().length() < 6) {
            throw new IllegalArgumentException("密码长度至少6位");
        }

        User existingUser = userMapper.selectByName(user.getUsername());
        if (existingUser != null) {
            throw new IllegalArgumentException("用户名已存在");
        }

        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            User existingPhoneUser = userMapper.selectByPhone(user.getPhone());
            if (existingPhoneUser != null) {
                throw new IllegalArgumentException("手机号已存在");
            }
        }

        return this.save(user);
    }

    @Override
    public String updateAvatar(String username, MultipartFile avatarFile) throws Exception {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }

        if (avatarFile == null || avatarFile.isEmpty()) {
            throw new IllegalArgumentException("头像文件不能为空");
        }

        User user = userMapper.selectByName(username);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        String originalFilename = avatarFile.getOriginalFilename();
        String fileExtension = "";

        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String newFilename = UUID.randomUUID().toString() + fileExtension;

        String uploadDir = "uploads/avatar";
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(newFilename);
        avatarFile.transferTo(filePath.toFile());

        String avatarUrl = "/uploads/avatar/" + newFilename;

        userMapper.updateAvatarByUsername(username, avatarUrl);

        return avatarUrl;
    }

    @Override
    public boolean resetPassword(String phone, String newPassword) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("手机号不能为空");
        }

        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("新密码长度至少6位");
        }

        User user = userMapper.selectByPhone(phone);
        if (user == null) {
            throw new IllegalArgumentException("手机号不存在");
        }

        user.setPassword(newPassword);
        return this.updateById(user);
    }
}
