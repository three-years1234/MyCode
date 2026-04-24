package com.example.easyweibo.web.UserService;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.easyweibo.web.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface UserService extends IService<User> {
    boolean query(String username, String password);
    User getByUsername(String username);
    User getByPhone(String phone);
    boolean register(User user);
    String updateAvatar(String username, MultipartFile avatarFile) throws Exception;
    boolean resetPassword(String phone, String newPassword);
}
