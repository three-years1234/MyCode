package com.example.easyweibo.web.UserMapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.easyweibo.web.entity.Like;
import org.apache.ibatis.annotations.*;

@Mapper
public interface LikeMapper extends BaseMapper<Like> {
    @Select("SELECT * FROM like WHERE user_id = #{userId} AND target_id = #{targetId}")
    Like selectByUserIdAndTargetId(Long userId, Long targetId);

    @Insert("INSERT INTO like (user_id, target_id, target_type, is_like, create_time) VALUES (#{userId}, #{targetId}, #{targetType}, #{isLike}, #{createTime})")
    int insertLike(Like like);

    @Delete("DELETE FROM like WHERE user_id = #{userId} AND target_id = #{targetId}")
    int deleteByUserIdAndTargetId(Long userId, Long targetId);

    @Select("SELECT COUNT(*) FROM like WHERE target_id = #{targetId} AND target_type = 'POST'")
    int getLikeCount(Long targetId);

    @Select("SELECT COUNT(*) FROM like WHERE user_id = #{userId} AND target_id = #{targetId} AND target_type = 'POST'")
    int hasLiked(Long userId, Long targetId);
}