// package com.meerkatgram.v1.global.error;
//
// import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
// import com.meerkatgram.v1.global.error.custom.BusinessException;
// import com.meerkatgram.v1.global.response.GlobalResponseDTO;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.http.ResponseEntity;
// import org.springframework.http.converter.HttpMessageNotReadableException;
// import org.springframework.web.bind.MethodArgumentNotValidException;
// import org.springframework.web.bind.annotation.ExceptionHandler;
// import org.springframework.web.bind.annotation.RestControllerAdvice;
// import org.springframework.web.method.annotation.HandlerMethodValidationException;
// import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
// import org.springframework.web.multipart.MultipartException;
//
// @Slf4j // 로깅처리를 하겠다는 어노테이션임.
// @RestControllerAdvice   // 스프링 부트에게 글로벌 핸들러 익셉션이라고 알려주는 어노테이션임.
// public class GlobalExceptionHandler {
// // 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓 비즈니스 엑셉션 관련 핸들링 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
//
//     /**
//      * Meerkatgram 커스텀 예외 처리
//      * @param exception businessException
//      * @return 응답
//      */
//     @ExceptionHandler(BusinessException.class)
//     public ResponseEntity<GlobalResponseDTO<Void>> handle(BusinessException exception){
//         // 서버의 문제로 인해서 발생하는 에러들(보통 500번대 에러) -> 운영 설정의 로그에 남겨야 한다.
//         if(exception.getCustomErrorCode().getHttpStatus().is5xxServerError()){
//             log.error(exception.getMessage(), exception);
//         } else {
//             log.debug(exception.getMessage(), exception);
//         }
//
//         return ResponseEntity
//             .status(exception.getCustomErrorCode().getHttpStatus())
//             .body(GlobalResponseDTO.error(exception.getCustomErrorCode()));
//     }
//     // 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓 유효성 관련 핸들링 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
//     @ExceptionHandler({
//         //     여러개의 익셉션을 받을 때에는 {}를 사용하면 됨.
//         //  Detail 하게 간다면 총 3가지 예외로 구분 가능
//         //     첫번째 예외
//         MethodArgumentNotValidException.class, // DTO 객체 내에서 유효성 체크 예외가 발생했을 때 사용.
//         //     두번째 예외
//         HandlerMethodValidationException.class, // @PathVariable @RequestParam에서 선언한 제약 조건들을 위반했을 때 사용.
//         //     세번째 예외
//         HttpMessageNotReadableException.class, // Request Body가 없거나 JSON 형식이 잘못되었었 때 사용.
//         MultipartException.class, // 형식이 잘못된 multipart 요청에서 사용.
//         org.apache.tomcat.util.http.InvalidParameterException.class, //인코딩이 깨졌거나, 파라미터의 개수 초과
//         // 동명의 클래스명을 하나의 클래스 내에서 사용해야할 때에는 패키지 주소를 별도로 지정을 해줘서 사용이 가능함.
//         MethodArgumentTypeMismatchException.class // 컨트롤러 메소드의 파라미터에 전달된 값이 기대하는 타입으로 변환하지 못할 경우
//         // 즉, 컨트롤러 레벨에서 세그먼트 파라미터를 받아서 검증을 할 때, 받아온 세그먼트 타입이 파라미터 타입으로 형 변환이 안될 때 사용.
// // 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓 AI 정리 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
//         // MethodArgumentNotValidException.class, // @Valid로 DTO의 유효성을 검사하다가 실패했을 때.
//         // HandlerMethodValidationException.class, // 컨트롤러 메서드의 매개변수 등을 직접 검증하다가 실패했을 때.
//         // HttpMessageNotReadableException.class, // 요청 본문을 읽거나 DTO로 변환하지 못했을 때. 예: 잘못된 JSON 형식.
//         // MultipartException.class, // 파일 업로드 등 multipart 요청을 처리하다가 문제가 발생했을 때.
//         // org.apache.tomcat.util.http.InvalidParameterException.class // 톰캣이 요청 파라미터를 처리하다가 잘못된 값을 발견했을 때.
//         // MethodArgumentTypeMismatchException.class // @PathVariable 또는 @RequestParam 값이 기대한 자료형으로 변환되지 못했을 때.
//     })
//     public ResponseEntity<GlobalResponseDTO<Void>> handle(Exception e){
//         log.debug(CustomErrorCode.INVALID_PARAMETER_ERROR.name(), e);
//
//         return ResponseEntity
//             .status(CustomErrorCode.INVALID_PARAMETER_ERROR.getHttpStatus())
//             .body(
//                 GlobalResponseDTO.error(CustomErrorCode.INVALID_PARAMETER_ERROR));
//
//     }
//     @ExceptionHandler(Exception.class)
//     public ResponseEntity<GlobalResponseDTO<Void>> otherHandle(Exception exception) {
//         log.error(exception.getMessage(), exception);
//
//         return ResponseEntity
//             .status(CustomErrorCode.SYSTEM_ERROR.getHttpStatus())
//             .body(GlobalResponseDTO.error(CustomErrorCode.SYSTEM_ERROR));
//
//     }
// }
package com.meerkatgram.v1.global.error;

import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.InvalidParameterException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<GlobalResponseDTO<Void>> generateErrorResponse(CustomErrorCode customErrorCode) {
        return ResponseEntity
            .status(customErrorCode.getHttpStatus())
            .body(GlobalResponseDTO.error(customErrorCode));
    }

    /**
     * 미어켓그램의 커스텀 Exceptions 처리
     * @param e BusinessException
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(BusinessException e) {
        // 서버의 문제(5xx)는 운영 설정의 로그에도 남김
        if(e.getCustomErrorCode().getHttpStatus().is5xxServerError()) {
            log.error(e.getMessage(), e);
        } else {
            log.debug(e.getMessage(), e);
        }

        return this.generateErrorResponse(e.getCustomErrorCode());
    }

    // ------------------------------------
    // 이하 Spring에서 발생하는 Exceptions
    // ------------------------------------
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(AccessDeniedException e) {
        log.debug(CustomErrorCode.FORBIDDEN_ERROR.name(), e);
        // 현재 로그인한 사용자의 정보를 컨텍스트에서 확인
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // 로그인하지 않은 익명 사용자가 접근한 경우 (인증 실패 - 401)
        if (authentication instanceof AnonymousAuthenticationToken) {
            return this.generateErrorResponse(CustomErrorCode.UNAUTHENTICATED_ERROR); // E02
        }

        // 로그인은 했으나 권한(Role)이 부족한 경우 (인가 실패 - 403)
        return this.generateErrorResponse(CustomErrorCode.FORBIDDEN_ERROR);
    }

    // 요청의 값이나 형식이 잘못된 경우 (E21)
    @ExceptionHandler({
        MethodArgumentNotValidException.class          // 요청 본문 DTO의 검증 실패
        , HandlerMethodValidationException.class       // 경로 번호 같은 값의 제약조건(@Min 등) 위반
        , MethodArgumentTypeMismatchException.class    // 값의 타입이 맞지 않음 (예: 번호 자리에 문자)
        , HttpMessageNotReadableException.class        // 본문이 없거나 JSON 형식이 잘못됨
        , MultipartException.class                     // 형식이 잘못된 multipart 요청 (용량 초과는 별도 처리기)
        , InvalidParameterException.class              // 깨진 인코딩, 매개변수 개수 초과 (Tomcat)
    })
    public ResponseEntity<GlobalResponseDTO<Void>> handleInvalidRequest(Exception e) {
        log.debug(CustomErrorCode.INVALID_PARAMETER_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.INVALID_PARAMETER_ERROR);
    }

    // 지원하지 않는 HTTP 메서드
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(HttpRequestMethodNotSupportedException e) {
        log.debug(CustomErrorCode.METHOD_NOT_ALLOWED_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.METHOD_NOT_ALLOWED_ERROR);
    }

    // 지원하지 않는 Content-Type
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(HttpMediaTypeNotSupportedException e) {
        log.debug(CustomErrorCode.UNSUPPORTED_MEDIA_TYPE_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.UNSUPPORTED_MEDIA_TYPE_ERROR);
    }

    // 업로드 허용 용량 초과
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(MaxUploadSizeExceededException e) {
        log.debug(CustomErrorCode.PAYLOAD_TOO_LARGE_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.PAYLOAD_TOO_LARGE_ERROR);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(NoResourceFoundException e) {
        log.debug(CustomErrorCode.NOT_FOUND_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.NOT_FOUND_ERROR);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(DataAccessException e) {
        log.error("DB 에러", e);
        return this.generateErrorResponse(CustomErrorCode.DB_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(Exception e) {
        log.error("시스템 에러", e);
        return this.generateErrorResponse(CustomErrorCode.SYSTEM_ERROR);
    }
}