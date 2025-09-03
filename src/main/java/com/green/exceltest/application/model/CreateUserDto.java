package com.green.exceltest.application.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@Builder
@ToString
public class CreateUserDto {
    private String userRole;
    private String loginId;
    private String password;
    private String userName;
    private String birthDate;
    private String gender;
    private String address;
    private String email;
    private String phone;
    private String addDetail;

}
