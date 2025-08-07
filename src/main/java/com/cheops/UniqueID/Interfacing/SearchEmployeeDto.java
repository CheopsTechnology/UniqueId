package com.cheops.UniqueID.Interfacing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class SearchEmployeeDto {
    private String firstName;
    private String lastName;
    private String employeeNo;
}
