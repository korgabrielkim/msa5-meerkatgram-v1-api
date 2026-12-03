// package의 경우, xml 파일의 namespace와 연결할 때 필요함.
package com.meerkatgram.v1.domain.post.mapper;

import com.meerkatgram.v1.domain.post.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// 맵퍼라고 시스템에 알려 주기 위한 어노테이션.
@Mapper
public interface PostMapper {
    // Mapper에는 추상 메소드만 말들어 주면됨.

    // for 삭제되지 않는 게시글 목록 조회
    // 제너릭으로 <Post 엔티티가 들어간 것임> @Param 어노테이션 다음에 동적으로 바뀌는 파라미터를 넣어 준다고 보면 됨.
    // query에는 프리패어스테이먼트 ${}을 사용해서 넣을 것임.
        // Query 예시
        // select *
        // from posts
        // limit${offset}, ${limit}
    List <Post> pagination(@Param("offset") int offset, @Param("limit") int limit);
    // @Param을 사용하지 않을 수도 있지만, 사용하지 않는 경우에는 파라미터의 순서를 신경 써서 넣어야함.(순차적 대입)

}
