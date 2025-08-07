package com.cheops.UniqueID.Data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class EmployeeAlias {
    private String employeeNo;
    private String alias;
}
