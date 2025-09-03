package com.green.exceltest.common.util;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Component // 빈등록
public class MyFileUtils {
    private final String uploadPath;

    public String getUploadPath() {
        return uploadPath;
    }

    // 객체 생성할때 string uploadPath에 뭘 넣냐를 @value가 알려줌
    // yml에 있는 constants. file.directory 어쩌구에 있는 문자열을 가져옴 uploadPath에 담길거임
    public MyFileUtils(@Value("${constants.file.directory}") String uploadPath) {
        log.info("MyFileUtils - 생성자: {}", uploadPath);
        this.uploadPath = uploadPath;
    }

    // 경로 설정했는데 폴더가 없으면 폴더 생성함
    public void makeFolders(String path) {
        File file = new File(uploadPath, path);
        if(!file.exists()) {
            file.mkdirs();
        }
    }

    //파일명에서 확장자 추출(.포함 )
    public String getExt(String fileName) {
        int lastIdx = fileName.lastIndexOf(".");
        return fileName.substring(lastIdx);
    }

    //랜덤파일명 생성
    public String makeRandomFileName() {
        // UUID:자바에서 제공하는 static 메소드
        // 랜덤한 영어문자와 숫자가 섞인 문자열을 토해냄
        return UUID.randomUUID().toString();
    }

    //랜덤파일명 + 확장자 생성하여 리턴(원본 파일명은 버림)
    public String makeRandomFileName(String originalFileName) {
        return makeRandomFileName() + getExt(originalFileName);
    }

    public String makeRandomFileName(MultipartFile file) {
        String originalFileName = file.getOriginalFilename();
        return makeRandomFileName(originalFileName);
    }


    //일단 가져오면 임시로 어딘가에 저장함 그걸 이동시킬거임
    //파일을 원하는 경로에 저장
    public void transferTo(MultipartFile mf, String path) throws IOException {
//        File f = new File(uploadPath, path);
//        log.info("origin-file: {}", f.getAbsolutePath());

        //file로 하니까 뭔 이슈가 생겨서 path로 함
        Path transPath = Paths.get(String.format("%s/%s", uploadPath, path)).toAbsolutePath();
        log.info("transPath: {}", transPath.toString());
//        File file = transPath.toFile();
//        log.info("path-file: {}", file.getAbsolutePath());
        mf.transferTo(transPath.toFile());
    }

    //폴더 삭제, e.g. "user/1"
    //재귀호출(지가 지를 호출함), 보통 밑에밑에밑에 있는데 몇단계가 있을지 모를때 사용하면 좋다
    // 예) A폴더 밑에 B폴더가 있고 B밑에 C가 있고 ... 근데 나는 A밑에 모든걸 지우고 싶음 이럴때 사용
    public void deleteFolder(String path, boolean deleteRootFolder) {
        File folder = new File(path);
        if(folder.exists() && folder.isDirectory()) { //폴더가 존재하면서 디렉토리인가?
            File[] includedFiles = folder.listFiles();

            for(File f : includedFiles) {
                if(f.isDirectory()) {
                    deleteFolder(f.getAbsolutePath(), true);
                } else {
                    f.delete();
                }
            }

            if(deleteRootFolder) {
                folder.delete();
            }
        }

    }
}
