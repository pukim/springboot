package com.example.demo.config.interceptor;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import io.lettuce.core.json.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.core.io.JsonStringEncoder;

@Service
public class LoggingService {
	@Async
	public void excuteAccessLog(HttpServletRequest request, int responseCode, String  responseBody, String trace) {
		 
		
	}
	

	// 요철 로깅
	public void initAccessLog(HttpServletRequest request, JsonObject sessionObj) {

 
	}
}
	
