package com.cheops.UniqueID.Interfacing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class EmployeeTypeDto {
    private String optionName;
    private String optionValue;
}
