package com.example.easyweibo.web.UserMapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.easyweibo.web.entity.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    @Select("SELECT * FROM user WHERE username = #{username}")
    User selectByName(String username);

    @Select("SELECT * FROM user WHERE phone = #{phone}")
    User selectByPhone(String phone);

    @Select("SELECT * FROM user WHERE username = #{username} OR phone = #{phone}")
    User selectByUsernameOrPhone(String username, String phone);

    int insertUser(User user);

    int updateAvatarByUsername(String username, String avatar);

    int updatePasswordByUsername(String username, String newPassword);
}
