package com.meerkatgram.v1.domain.auth.service;

import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.auth.response.AuthResponseDTO;
import com.meerkatgram.v1.domain.user.entity.User;
import com.meerkatgram.v1.domain.user.mapper.UserMapper;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.security.jwt.JwtPayloadDTO;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    // private final JwtProperties jwtProperties;
    private final JwtProvider jwtProvider;

    @Transactional(rollbackFor = Exception.class)
    public AuthResponseDTO login(LoginRequestDTO loginRequestDTO){

        // 이메일로 유저 정보를 획득 & 가입 여부 체크
        User user = userMapper.findByEmail(loginRequestDTO.email())
            // Optional이 빈 객체일 때 Exception을 던진다는 의미.
            .orElseThrow(()->
                new BusinessException(CustomErrorCode.LOGIN_FAILED_ERROR,"아이디와 비밀번호를 확인해 주세요."));
        // 탈퇴 여부 확인
        if (user.getIsWithdraw()){
            throw new BusinessException(CustomErrorCode.LOGIN_FAILED_ERROR, "탈퇴한 회원입니다.");
        }
        // 비밀번호 체크
        if (!passwordEncoder.matches(loginRequestDTO.password(), user.getPassword())){
            throw new BusinessException(CustomErrorCode.LOGIN_FAILED_ERROR, "아이디와 비밀번호를 확인해 주세요.");
        }
        // 토큰 생성
        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getRole());
        String refreshToken = jwtProvider.generateRefreshToken(user.getId(),user.getRole());
        // 리프레시 토큰 DB 저장
        userMapper.updateRefreshToken(user.getId(), refreshToken);

        // 컨트롤러에 유저 정보와 토큰 반환
        return AuthResponseDTO.from(user, accessToken, refreshToken);
    }

    // @Transactional(rollbackFor = Exception.class) -> 어떠한 예외가 발생해도 DB를 롤백하겠다는 의미임.
    @Transactional(rollbackFor = Exception.class)
    public AuthResponseDTO reissue(String refreshToken){
        // 리프래시 토큰 검증 및 클레임 추출
        JwtPayloadDTO jwtPayloadDTO = jwtProvider.extractRefreshTokenClaims(refreshToken);

        // 유저 획득 및 가입 여부 확인
        User user = userMapper.findById(jwtPayloadDTO.userId())
            .orElseThrow(()-> new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "유효하지 않는 회원의 토큰입니다."));

        // 탈퇴 여부 확인
        if (user.getIsWithdraw()){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "탈퇴한 회원입니다.");
        }

        // 비로그인 상태 확인 -> 백앤드 입장에서는 거부 하는 것이 맞음.
        if(user.getRefreshToken() == null){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "비로그인 상태입니다.");
        }

        // 리프레시 토큰 일치 확인
        if(!refreshToken.equals(user.getRefreshToken())){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "토큰이 일치하지 않습니다.");
        }

        // 토큰 생성
        String newAccessToken = jwtProvider.generateAccessToken(user.getId(), user.getRole());
        String newRefreshToken = jwtProvider.generateRefreshToken(user.getId(),user.getRole());

        // // 리프레시 토큰 DB 저장 -> 해당 코드가 살아 있으면 roateRefreshToken 처리시 항상 새로운 토큰으 셋팅 되어 있기에 이전 토큰 매칭이 불가능함.
        // userMapper.updateRefreshToken(user.getId(), newRefreshToken);

        // 인증 정보 생성하는 처리
        AuthResponseDTO authResponseDTO = AuthResponseDTO.from(user, newAccessToken, newRefreshToken);

        // 클라인언트 실수로 (따딱 클릭 등으로) 리프래쉬 토큰을 두번 요청했을 경우,
        // 같은 리프래시 토큰으로 먼저 처리된 요청이 있는지 확인
        if(userMapper.rotateRefreshToken(user.getId(), refreshToken, newRefreshToken) == 0){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "이미 사용한 토큰입니다.");
        }

        return authResponseDTO;

    }
// 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓 로그아웃 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
    @Transactional(rollbackFor = Exception.class)
    public void logout(long userId){
        // 유저 정보 획득
        User user = userMapper.findById(userId)
            .orElseThrow(()-> new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "유효하지 않은 회원입니다"));

        // DB에 저장한 리프래시 토큰 파기(NULL 갱신)
        userMapper.updateRefreshToken(user.getId(), null);
    }
}
