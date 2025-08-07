package com.cheops.UniqueID.Interfacing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Date;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class EmployeeDto {
    private String employeeType;
    private String firstName;
    private String LastName;
    private String companyName;
    private Date inServiceDate;
    private String no;
    private Date creationDate;
}
