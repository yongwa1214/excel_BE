package com.green.exceltest.application;


import com.green.exceltest.application.model.CreateUserDto;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper {
    String find(String userRole);


    int save(CreateUserDto dto);
}
