package com.meerkatgram.v1.global.error;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartException;

@Slf4j // 로깅처리를 하겠다는 어노테이션임.
@RestControllerAdvice   // 스프링 부트에게 글로벌 핸들러 익셉션이라고 알려주는 어노테이션임.
public class GlobalExceptionHandler {
// 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓 비즈니스 엑셉션 관련 핸들링 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓

    /**
     * Meerkatgram 커스텀 예외 처리
     * @param exception businessException
     * @return 응답
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(BusinessException exception){
        // 서버의 문제로 인해서 발생하는 에러들(보통 500번대 에러) -> 운영 설정의 로그에 남겨야 한다.
        if(exception.getCustomErrorCode().getHttpStatus().is5xxServerError()){
            log.error(exception.getMessage(), exception);
        } else {
            log.debug(exception.getMessage(), exception);
        }

        return ResponseEntity
            .status(exception.getCustomErrorCode().getHttpStatus())
            .body(GlobalResponseDTO.error(exception.getCustomErrorCode()));
    }
// 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓 유효성 관련 핸들링 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
    @ExceptionHandler({
    //     여러개의 익셉션을 받을 때에는 {}를 사용하면 됨.
    //  Detail 하게 간다면 총 3가지 예외로 구분 가능
    //     첫번째 예외
        MethodArgumentNotValidException.class, // DTO 객체 내에서 유효성 체크 예외가 발생했을 때 사용.
    //     두번째 예외
        HandlerMethodValidationException.class, // @PathVariable @RequestParam에서 선언한 제약 조건들을 위반했을 때 사용.
    //     세번째 예외
        HttpMessageNotReadableException.class, // Request Body가 없거나 JSON 형식이 잘못되었었 때 사용.
        MultipartException.class, // 형식이 잘못된 multipart 요청에서 사용.
        org.apache.tomcat.util.http.InvalidParameterException.class, //인코딩이 깨졌거나, 파라미터의 개수 초과
        // 동명의 클래스명을 하나의 클래스 내에서 사용해야할 때에는 패키지 주소를 별도로 지정을 해줘서 사용이 가능함.
        MethodArgumentTypeMismatchException.class // 컨트롤러 메소드의 파라미터에 전달된 값이 기대하는 타입으로 변환하지 못할 경우
        // 즉, 컨트롤러 레벨에서 세그먼트 파라미터를 받아서 검증을 할 때, 받아온 세그먼트 타입이 파라미터 타입으로 형 변환이 안될 때 사용.
// 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓 AI 정리 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
        // MethodArgumentNotValidException.class, // @Valid로 DTO의 유효성을 검사하다가 실패했을 때.
        // HandlerMethodValidationException.class, // 컨트롤러 메서드의 매개변수 등을 직접 검증하다가 실패했을 때.
        // HttpMessageNotReadableException.class, // 요청 본문을 읽거나 DTO로 변환하지 못했을 때. 예: 잘못된 JSON 형식.
        // MultipartException.class, // 파일 업로드 등 multipart 요청을 처리하다가 문제가 발생했을 때.
        // org.apache.tomcat.util.http.InvalidParameterException.class // 톰캣이 요청 파라미터를 처리하다가 잘못된 값을 발견했을 때.
        // MethodArgumentTypeMismatchException.class // @PathVariable 또는 @RequestParam 값이 기대한 자료형으로 변환되지 못했을 때.
    })
    public ResponseEntity<GlobalResponseDTO<Void>> handle(Exception e){
        log.debug(CustomErrorCode.INVALID_PARAMETER_ERROR.name(), e);

        return ResponseEntity
            .status(CustomErrorCode.INVALID_PARAMETER_ERROR.getHttpStatus())
            .body(
                GlobalResponseDTO.error(CustomErrorCode.INVALID_PARAMETER_ERROR));

    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalResponseDTO<Void>> otherHandle(Exception exception) {
        log.error(exception.getMessage(), exception);

        return ResponseEntity
            .status(CustomErrorCode.SYSTEM_ERROR.getHttpStatus())
            .body(GlobalResponseDTO.error(CustomErrorCode.SYSTEM_ERROR));

    }

}
