// package의 경우, xml 파일의 namespace와 연결할 때 필요함.
package com.meerkatgram.v1.domain.post.mapper;

import com.meerkatgram.v1.domain.post.entity.Post;
import com.meerkatgram.v1.domain.post.entity.PostWithAuthor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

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


// 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
//     삭제 되지 않은 게시글(작성자 정보 포함) 조회
// 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
//  매소드명 : 기능(조회 기능은 주로 find)과 함께 사용될 객체(Author) 그리고 PK(ID)로 사용될 키를 이용해서 작명하는 경우가 많음.
    Optional<PostWithAuthor> findWithAuthorById(@Param("id") Long id);
//  optional : null 올 수 있는 객체니까 null 처리를 하라고 강제성을 부여하는 객체임. Optional을 사용하면 null 처리를 하지 않으면, 빨간줄이 생김.

}
