package com.chhabinath.ai.emailresponse.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chhabinath.ai.emailresponse.model.EmailRequest;
import com.chhabinath.ai.emailresponse.service.EmailGeneratorService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/v1/api/email")
@AllArgsConstructor
@CrossOrigin(origins = "*")
public class EmailGeneratorController {
	
	private final EmailGeneratorService emailResponseService;
	
	@PostMapping("/generate")
	public ResponseEntity<String> generateEmail(@RequestBody EmailRequest emailRequest){
		String respone = emailResponseService.generateEmailReply(emailRequest);
		return ResponseEntity.ok(respone);
	}
	
	

}
