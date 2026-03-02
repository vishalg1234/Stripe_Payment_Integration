package com.hulkhiretech.payments.service.impl;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.google.gson.Gson;
import com.hulkhiretech.payments.constants.Constant;
import com.hulkhiretech.payments.constants.ErrorCodeEnum;
import com.hulkhiretech.payments.dto.CreatePaymentDTO;
import com.hulkhiretech.payments.dto.PaymentDTO;
import com.hulkhiretech.payments.dto.stripe.StripeError;
import com.hulkhiretech.payments.dto.stripe.StripeErrorWrapper;
import com.hulkhiretech.payments.exception.StripeProviderException;
import com.hulkhiretech.payments.http.HttpRequest;
import com.hulkhiretech.payments.http.HttpServiceEngine;
import com.hulkhiretech.payments.pojo.LineItem;
import com.hulkhiretech.payments.service.interfaces.PaymentService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j

public class PaymentServiceImpl implements PaymentService {


	private HttpServiceEngine httpServiceEngine;

	private Gson gson;

	@Value("${stripe.create-session-url}")
	private String createSessionUrl;

	@Value("${stripe.api-key}")
	private String apiKey;

	@Value("${stripe.get-session-url}")
	private String getSessionUrl;

	@Value("${stripe.expire-session-url}")
	private String expireSessionUrl;




	public PaymentServiceImpl(HttpServiceEngine httpServiceEngine, Gson gson) {

		this.httpServiceEngine = httpServiceEngine;
		this.gson = gson;	

	}

	@Override
	public PaymentDTO  createPayment(CreatePaymentDTO createPaymentDTO) {



		log.info("invoked createPayment || createPaymentDTO: {}", createPaymentDTO);

		// Stripe PSP createSession API call

		if(createPaymentDTO.getSuccessUrl() == null) {
			log.error("Throwing error");
			throw new StripeProviderException("30001","Success URL is not valid",null);
		}


		HttpHeaders httpHeaders = new HttpHeaders();


		httpHeaders.setBasicAuth(apiKey,"null");
		httpHeaders.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE);

		// Prepare form-urlencoded request body TODO replace with functional values

		MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();

		requestBody.add(Constant.MODE, Constant.PAYMENT_MODE);
		requestBody.add(Constant.SUCCESS_URL, createPaymentDTO.getSuccessUrl());
		requestBody.add(Constant.CANCEL_URL, createPaymentDTO.getCancelUrl());

		for(int i = 0;i< createPaymentDTO.getLineItems().size();i++) {
			LineItem lineItem = createPaymentDTO.getLineItems().get(i);
			//			requestBody.add("line_items["+i+"][price_data][currency]", lineItem.getCurrency());
			//			
			//			requestBody.add("line_items["+i+"][quantity]", String.valueOf(lineItem.getQuantity()));
			//			
			//			requestBody.add("line_items["+i+"][price_data][product_data][name]", lineItem.getProductName());
			//			
			//			requestBody.add("line_items["+i+"][price_data][unit_amount]", String.valueOf(lineItem.getUnitAmount()));
			//			
			requestBody.add(String.format(Constant.LINE_ITEM_QUANTITY, i), String.valueOf(lineItem.getQuantity()));
			requestBody.add(String.format(Constant.LINE_ITEM_CURRENCY, i), lineItem.getCurrency());
			requestBody.add(String.format(Constant.LINE_ITEM_PRODUCT_NAME, i), lineItem.getProductName());
			requestBody.add(String.format(Constant.LINE_ITEM_UNIT_AMOUNT, i), String.valueOf(lineItem.getUnitAmount()));

		}

		//		requestBody.add("line_items[0][price_data][currency]", "EUR");
		//		requestBody.add("line_items[0][quantity]", "2");
		//		requestBody.add("line_items[0][price_data][product_data][name]", "Smart Watch");
		//		requestBody.add("line_items[0][price_data][unit_amount]", "1000");



		HttpRequest httpRequest = HttpRequest.builder()
				.method(HttpMethod.POST)
				.url(createSessionUrl)
				.headers(httpHeaders)
				.requestBody(requestBody)
				.build();


		ResponseEntity<String> response = httpServiceEngine.makeHttpCall(httpRequest);
		log.info("Response from httpServiceEngine:" + response);

//		PaymentDTO paymentDto = gson.fromJson(response.getBody(), PaymentDTO.class);
                  
		PaymentDTO paymentDto = processResponse(response);
		log.info("Converted to DTO paymentDTO" + paymentDto);
		return paymentDto;
	}
	
	private PaymentDTO processResponse(ResponseEntity<String> response) {
		// handle success.
		if(response.getStatusCode().is2xxSuccessful()) {
			// convert to success java object structure. If we get valid url, then return success object
			log.info("Success response received. response:"	+ response);
			PaymentDTO paymentDto = gson.fromJson(
					response.getBody(), PaymentDTO.class);
			
			if (paymentDto != null & paymentDto.getUrl() != null) {// we got 2xx with a url
				log.info("Got success url from Stripe. returning paymentDto:" + paymentDto);
				return paymentDto;
			}
			
			log.error("GOT 2xx but no url in response.");
		}
		
		
		// handle failure.
		
		StripeErrorWrapper errorObj = gson.fromJson(response.getBody(), StripeErrorWrapper.class);
		
		log.error("Error response received. errorObj:" + errorObj);
		
		if(errorObj != null && errorObj.getError() != null) {
			log.error("Error response received. errorObj:" + errorObj);
			
			/* 
			 * For every error from Stripe we will return STRIPE_PSP_ERROR code,
			 * however message will by dynamic based on what stripe is returning.
			 * Pass the HttpStatus which we are receiving from Stripe.
			 */
			
			throw new StripeProviderException(
					ErrorCodeEnum.STRIPE_PSP_ERROR.getErrorCode(), 
					prepareErrorMessage(errorObj.getError()),
					HttpStatus.valueOf(response.getStatusCode().value()));		
		}
		
		log.error("Raising Generic error, Unable to get valid error object structure");
		
		throw new StripeProviderException(
				ErrorCodeEnum.GENERIC_ERROR.getErrorCode(), 
				ErrorCodeEnum.GENERIC_ERROR.getErrorMessage(),
				HttpStatus.INTERNAL_SERVER_ERROR);
		
	
		
	}
	
	private String prepareErrorMessage(StripeError stripeError) {
		return stripeError.getType()
				+ ":" + stripeError.getCode()
				+ ":" + stripeError.getParam()
		        + ":" + stripeError.getMessage();
	}
		
		
		

	@Override
	public PaymentDTO getPayment(String id) {
		// TODO Auto-generated method stub

		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.setBasicAuth(apiKey,"null");

		HttpRequest httpRequest = HttpRequest.builder()
				.method(HttpMethod.GET)
				.url(getSessionUrl.replace(Constant.SESSION_ID,id) )
				.requestBody(Constant.EMPTY_STRING)
				.headers(httpHeaders)
				.build();


		ResponseEntity<String> response = httpServiceEngine.makeHttpCall(httpRequest);
		log.info("Response from httpServiceEngine:" + response);

		PaymentDTO paymentDto = gson.fromJson(response.getBody(), PaymentDTO.class);
		log.info("Converted to DTO paymentDTO" + paymentDto);

		return paymentDto;



	}
	@Override
	public PaymentDTO expirePayment(String id) {

		// TODO Auto-generated method stub

		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.setBasicAuth(apiKey,"null");

		HttpRequest httpRequest = HttpRequest.builder()
				.method(HttpMethod.POST)
				.url(expireSessionUrl.replace(Constant.SESSION_ID,id))
				.requestBody(Constant.EMPTY_STRING)
				.headers(httpHeaders)
				.build();

		ResponseEntity<String> response = httpServiceEngine.makeHttpCall(httpRequest);
		log.info("Response from httpServiceEngine:" + response);

		PaymentDTO paymentDto = gson.fromJson(response.getBody(), PaymentDTO.class);
		log.info("Converted to DTO paymentDTO" + paymentDto);

		return paymentDto;



	}
}
