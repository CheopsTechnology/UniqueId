package com.cheops.UniqueID.Interfacing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.sql.Date;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class InputEmployeeDto {
    private String employeeType;
    private String firstName;
    private String LastName;
    private String companyName;
    private Date inServiceDate;
}