package com.cheops.UniqueID.Interfacing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class EmployeeAliasDto {
    private String employeeNo;
    private String alias;
}
