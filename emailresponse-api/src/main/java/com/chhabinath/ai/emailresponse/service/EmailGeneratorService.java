package com.chhabinath.ai.emailresponse.service;

import com.chhabinath.ai.emailresponse.model.EmailRequest;

public interface EmailGeneratorService {

	String generateEmailReply(EmailRequest emailRequest);

}
