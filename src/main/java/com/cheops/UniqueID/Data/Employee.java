package com.cheops.UniqueID.Data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.sql.Date;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class Employee {
    private String employeeType;
    private String firstName;
    private String LastName;
    private String companyName;
    private Date inServiceDate;
    private String no;
    private Date creationDate;
}
