package com.hulkhiretech.payments.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.hulkhiretech.payments.constants.ErrorCodeEnum;
import com.hulkhiretech.payments.pojo.ErrorResp;

import lombok.extern.slf4j.Slf4j;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

	@ExceptionHandler(StripeProviderException.class)

	public ResponseEntity<ErrorResp> handleStripeProviderException(StripeProviderException ex) {
		log.error("StripeProviderException occured:",ex);

		//		ErrorResp errorResp = new ErrorResp(ex.getErrorCode(), ex.getErrorMessage());

//		ErrorResp errorResp = ErrorResp.builder()
//				.errorCode(ex.getErrorCode())
//				.errorMessage(ex.getErrorMessage())
//				.build();

		ErrorResp errorResp = new ErrorResp();
		errorResp.setErrorCode(ex.getErrorCode());
		errorResp.setErrorMessage(ex.getMessage());
		
		//		Map<String, Object> errorResponse = new LinkedHashMap<>();
		//        errorResponse.put("timestamp", LocalDateTime.now());
		//        errorResponse.put("errorCode", ex.getErrorCode());
		//        errorResponse.put("errorMessage", ex.getErrorMessage());
		//       errorResponse.put("httpStatus", ex.getHttpStatus().value());

		log.info("Returning errorRes:" + errorResp);

		return new ResponseEntity<>(errorResp,ex.getHttpStatus());
	}
	
	@ExceptionHandler(Exception.class)

	public ResponseEntity<ErrorResp> handleGenericException(StripeProviderException ex) {
		log.error("HandleGenericException occured:",ex);

		//		ErrorResp errorResp = new ErrorResp(ex.getErrorCode(), ex.getErrorMessage());
//
//		ErrorResp errorResp = ErrorResp.builder()
//				.errorCode(ex.getErrorCode())
//				.errorMessage(ex.getErrorMessage())
//				.build();
//

		//		Map<String, Object> errorResponse = new LinkedHashMap<>();
		//       errorResponse.put("timestamp", LocalDateTime.now());
		//        errorResponse.put("errorCode", ex.getErrorCode());
		//        errorResponse.put("errorMessage", ex.getErrorMessage());
		//        errorResponse.put("httpStatus", ex.getHttpStatus().value());
		
		ErrorResp errorResp = new ErrorResp();
		errorResp.setErrorCode(ErrorCodeEnum.GENERIC_ERROR.getErrorCode());
		errorResp.setErrorMessage(ErrorCodeEnum.GENERIC_ERROR.getErrorMessage());
		

		log.info("Returning errorRes:" + errorResp);

		return new ResponseEntity<>(errorResp,HttpStatus.INTERNAL_SERVER_ERROR);
	}


}
