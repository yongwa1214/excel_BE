package com.green.exceltest.application;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/create/user")
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<?> createUserAccount(@RequestPart MultipartFile excel,
                                               @RequestPart("data") String data){

        userService.processExcelFile();

        try {
            userService.processExcelFile(excel, data);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("파일 처리 중 오류 발생");
        }
        return ResponseEntity.ok(null);
    }



}
