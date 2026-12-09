package com.meerkatgram.v1.domain.post.entity;

// 엔티티의 작명 관습 : 테이블단수(+기능) ex) 코멘트까지 받는다면 PostWithComment

import lombok.Getter;

import java.time.LocalDateTime;

// 겟터는 내가 선언한 필더들을 획득할 수 있는 겟터 메소드를 자동으로 생성해주는 어노테이션.
// 겟터는 캡슐하와 연관 있으며, 쉽게 생각했을 때 읽기 모드로 공유하는 것이라고 보면 됨.
@Getter
public class Post {
    // private가 아닌 public으로 만들면 다양한 곳에서 사용을 했을 때, 어디서 해당 값이 세팅되고 변화가 되었는지 찾는 것이 어려움.
    // insert를 할때 id에 null의 값을 설정해서 보낼 수 있기에, 레퍼런스 타입을 이용 / 엔티티적은 기본적으로 프라이머리 타입을 잘 사용하지 않음.
    private Long id;
    private Long userID;
    // 자바에서 캐릭터는 한글자라고 생각하면 됨.
    private String content;
    private String image;
    // 자바에서 시분초까지 제공해주는 데이터 타입 : LocalDateTime
    private LocalDateTime createdAt;
    private LocalDateTime updateAt;
    private LocalDateTime deletedAt;
}
