package com.hulkhiretech.payments.controller;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hulkhiretech.payments.dto.CreatePaymentDTO;
import com.hulkhiretech.payments.dto.PaymentDTO;
import com.hulkhiretech.payments.pojo.CreatePaymentReq;
import com.hulkhiretech.payments.pojo.PaymentRes;
import com.hulkhiretech.payments.service.interfaces.PaymentService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/v1/payments")
@Slf4j
public class PaymentController {

	@Autowired
	private ModelMapper modelMapper;


	private PaymentService paymentSerivce;

	public PaymentController(PaymentService paymentService,ModelMapper modelMapper) {
		this.paymentSerivce = paymentService;
		this.modelMapper = modelMapper;
	}

	@PostMapping
	public ResponseEntity<PaymentRes> createPayment(@RequestBody CreatePaymentReq createPaymentReq) {


		log.info("invoked createPayment||createPaymentRea:" + createPaymentReq);


		// To receiver & convert to dto &  pass DTO to service
		// It converts the object from pojo to dto object
		CreatePaymentDTO paymentDTO = modelMapper.map(createPaymentReq, CreatePaymentDTO.class);


		// Call service layer
		log.info("Converted to DTO paymentDTO:" + paymentDTO);
		PaymentDTO  response = paymentSerivce.createPayment(paymentDTO);


		// Handle response from service layer & convert DTO to POJO & return to client
		PaymentRes paymentRes = modelMapper.map(response, PaymentRes.class);
		log.info("Returning paymentRes:" + paymentRes);	



		return  new ResponseEntity<>(paymentRes,
				HttpStatus.CREATED);



	}

	@GetMapping("/{id}")
	public ResponseEntity<PaymentRes> getPayment(@PathVariable String id) {
		log.info("invoked getPayment || id: {}", id);


		// To receiver & convert to dto &  pass DTO to service = This is NOT required here as we are only passing id

		// Call service layer
		PaymentDTO response = paymentSerivce.getPayment(id);


		// Handle response from service layer & convert DTO to POJO & return to client
		PaymentRes paymentRes = modelMapper.map(response, PaymentRes.class);
		log.info("Returning paymentRes:" + paymentRes);

		//		return "Get Payment Successfully: "+response;

		return  new ResponseEntity<>(paymentRes,
				HttpStatus.OK);

	}

	@PostMapping("/{id}/expire")
	public ResponseEntity<PaymentRes>expirePayment(@PathVariable String id) {
		log.info("invoked expirePayment || id: {}", id);

		// Call service layer
		PaymentDTO response = paymentSerivce.expirePayment(id);

		// Handle response from service layer & convert DTO to POJO & return to client
		PaymentRes paymentRes = modelMapper.map(response, PaymentRes.class);
		log.info("Returning paymentRes:" + paymentRes);

		return new ResponseEntity<>(paymentRes,HttpStatus.OK);

	}





}
