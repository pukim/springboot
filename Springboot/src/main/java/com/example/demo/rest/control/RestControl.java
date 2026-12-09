package com.example.demo.rest.control;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.example.demo.common.vo.FileUploadResponse;
import com.example.demo.common.vo.Response;
import com.example.demo.common.vo.SearchParams;
import com.example.demo.rest.service.RestService;

import lombok.Value;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/demo")
@Slf4j
public class RestControl {

	@Autowired
	private RestService   resetService;
	
	//@Value("${file.upload-dir}")
   // private String uploadDir;
	
	@GetMapping
    public Map getDemo(@RequestBody Map params) {
		Map result = new HashMap();
		
		result.put("id", "1000");
        result.put("name", "killer");

        return result;
	}

/*
    public CompletableFuture<ResponseEntity<Response>> getMailList(@RequestBody SearchParams params) throws Exception {
    	Response <RawValue> response = new Response <RawValue>();
    	Locale locale = LocaleContextHolder.getLocale();
    	
    	return restService.getMailList(params)
                .thenApply(result -> {
                    log.info("Controller: 결과 가공 및 반환 (Thread: {})", Thread.currentThread().getName());
                    response.setResult(Constants.SUCCESS_COMMON); 
	          	    response.setResultMessage(messageService.getMessage(Constants.SUCCESS_COMMON, locale));
	          	    response.setResponse(new RawValue(result));
	          	    
                    return ResponseEntity.ok(response);
         });
    }

   */

    @PostMapping(value = "/api/upload/files", consumes = {"multipart/form-data"})
    public ResponseEntity<List<FileUploadResponse>> uploadFiles(
        //  @RequestPart("data") ItemRequestDto requestDto,
    	//    @RequestPart("data") SearchParams params,
            @RequestPart("files") List<MultipartFile> files) {

       List<FileUploadResponse> responses = new ArrayList<>();

	   LocalDate date = LocalDate.now();
       DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
       
       String today = date.format(formatter);
       String uploadDir = "/dev/test";  
        
        File targetDir = new File(uploadDir, today);
        // 디렉토리 존재하지 않을 경우 생성
        if(!targetDir.exists()) {
        	targetDir.mkdir();
        }

        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;

            // 파일명 중복 방지를 위한 UUID 처리
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if(originalFilename != null && originalFilename.contains(".")) {
            	extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String storeFilename = String.format("%s%s", UUID.randomUUID(), extension);
	
	        log.info("{} ===> {}", originalFilename, storeFilename);
	        
	        try {    
                // 물리 디렉토리에 파일 저장
            	/*
                Path savePath = Paths.get(uploadDir).resolve(storeFilename);
                file.transferTo(savePath.toFile());
				*/
            	File destFile = new File(targetDir, storeFilename);
            	file.transferTo(destFile);
            	
                // HTTP 접근 가능한 URL 생성
                String fileSubPath = String.format("%s/%s", today, storeFilename);
                
                log.info(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
                log.info(fileSubPath);
                log.info("<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<");
                
                String fileUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                		                                    .path("/files/")
                		                                    .path(fileSubPath)
                		                                    .toUriString();
                
                responses.add(new FileUploadResponse(originalFilename, fileUrl));

            } catch (IOException e) {
                throw new RuntimeException("파일 저장 실패: " + originalFilename, e);
            }
        }

        return ResponseEntity.ok(responses);
    }
    
}
