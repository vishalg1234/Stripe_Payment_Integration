package com.hulkhiretech.payments.constants;

import lombok.Getter;

@Getter
public enum ErrorCodeEnum {
	
	GENERIC_ERROR("30000","Unable to process your request, please try again later"),
	UNABLE_To_Connect_TO_STRIPE_PSP("30002","Unable to connect  Stripe PSP");
	private String errorCode;
	private String errorMessage;
	ErrorCodeEnum(String errorCode, String errorMessage) {
		this.errorCode = errorCode;
		this.errorMessage = errorMessage;
	}
}
