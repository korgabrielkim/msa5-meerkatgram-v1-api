package com.meerkatgram.v1.domain.user.mapper;

import com.meerkatgram.v1.domain.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface UserMapper {
    // 자료가 없거나, 하나일 가능성이 높을 때 엔티티로 받으면 됨.
    Optional<User> findByEmail(@Param("email") String email);

    Optional<User> findByEmailWithDeleted(@Param("email") String email);

    Optional<User> findByNicknameWithDeleted(@Param("nickname") String nickname);

    Optional<User> findById(@Param("id") long id);

    int insert(User user);

    // 아래의 코드에는 null이 오면 안되는 상황이기에 long으로 객체 타입을 지정해줌.
    // 엔티티에서는 Long이었지만, 이미 UserMapper.xml을 통해서 id가 무조건 넘어 오게됨.
    int updateRefreshToken(@Param("id") long id, @Param(("refreshToken")) String refreshToken);

    int rotateRefreshToken(
        @Param("id") long id
        , @Param(("oldRefreshToken")) String oldRefreshToken
        , @Param(("newRefreshToken")) String newRefreshToken
    );
}
