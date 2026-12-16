package com.meerkatgram.v1.domain.user.mapper;

import com.meerkatgram.v1.domain.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface UserMapper {
    // 자료가 없거나, 하나일 가능성이 높을 때 엔티티로 받으면 됨.
    Optional<User> findByEmail(@Param("email") String email);
}
