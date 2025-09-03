package com.green.exceltest.application;

import com.green.exceltest.application.model.CreateUserDto;
import com.green.exceltest.application.model.FailedRow;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RequiredArgsConstructor
@Service
@Slf4j
public class UserService {
    private final UserMapper userMapper;

    public void processExcelFile(){
        CreateUserDto userDto = CreateUserDto.builder()
                .userRole("student")
                .loginId("20006")
                .password("1234")
                .userName("혁궁")
                .birthDate("2001-05-17")
                .gender("M")
                .address("가")
                .email("나")
                .phone("나")
                .addDetail("나")
                .build();

        log.info("루루루:{}",userDto );
        userMapper.save(userDto);

    }


    public void processExcelFile(MultipartFile excel, String userRole)throws IOException {

        Workbook workbook = null;
        // InputStream은 자바에서 데이터를 읽어오는 통로, 추상클래스
        // 업로드 된 엑셀 파일의 내용을 읽어오는 통로를 만드는 것
        try (InputStream excelInputStream = excel.getInputStream()) {
            String fileName = excel.getOriginalFilename();

            if (fileName.endsWith(".xls")) {
                workbook = new HSSFWorkbook(excelInputStream);   // 2003
            } else if (fileName.endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(excelInputStream);   // 2007 이상
            } else {
                throw new IllegalArgumentException("지원하지 않는 엑셀 형식입니다.");
            }

            // 첫 번째 시트 가져오기
            Sheet sheet = workbook.getSheetAt(0);

            // 저장 실패 행 목록
            List<FailedRow> failedRows = new ArrayList<>();

            // DB에 저장된 학번, 사번 MAX값 가져오기
            //int logId = Integer.parseInt(userMapper.findStudentMaxLoginIdByUserRole(userRole))+1;
            Integer logId = Integer.parseInt(userMapper.find(userRole))+1;

            //첫 행 건너뜀
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue; // 빈 행은 건너뜁니다.
                }

                try{

                Cell cell = row.getCell(1);
                String bDay;
                    if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                        // 엑셀 날짜를 Date 객체로 가져오기
                        Date date = cell.getDateCellValue();

                        // 원하는 문자열 형식으로 변환
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                        bDay = sdf.format(date);
                    } else {
                        // 혹시 문자열로 입력된 경우
                        DataFormatter formatter = new DataFormatter();
                        bDay = formatter.formatCellValue(cell);
                    }

                // 재정립 날짜 숫자만 바꿈
                String pwd = bDay.replace("-","");

                // 암호화
                String hashedPw = BCrypt.hashpw(pwd,BCrypt.gensalt());

                // 엑셀 행의 데이터를 DTO에 매핑
                CreateUserDto userDto = CreateUserDto.builder()
                        .userRole(userRole)
                        .loginId(String.valueOf(logId))
                        .password(hashedPw)
                        .userName(row.getCell(0).getStringCellValue())
                        .birthDate(bDay)
                        .gender(row.getCell(2).getStringCellValue())
                        .address(row.getCell(3).getStringCellValue())
                        .email(row.getCell(4).getStringCellValue())
                        .phone(row.getCell(5).getStringCellValue())
                        .addDetail(row.getCell(6).getStringCellValue())
                        .build();


                // 매핑된 DTO를 DB에 저장
                log.info("냐냐냐:{}",userDto );
                int result = userMapper.save(userDto);
                logId += 1;
                log.info("먀먀먕:",result);
                } catch (Exception e){
                    failedRows.add(new FailedRow(i, e.getMessage()));
                }
            }
        } catch (Exception e) {
            // RuntimeException 발생 시 자동으로 롤백됩니다.
            // 데이터베이스에 저장된 중간 데이터가 모두 취소됩니다.
            log.info("오류지롱~");
            throw new RuntimeException("엑셀 파일 처리 중 오류가 발생했습니다.", e);
        }
    }
}