package com.green.exceltest.application.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FailedRow {
    private int row;
    private String message;
}
