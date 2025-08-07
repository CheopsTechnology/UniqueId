package com.cheops.UniqueID.Interfacing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class OutputEmployeeDto {
    private String name;
    private String no;
    private boolean hasError;
    private String errorMessage;
    private ErrorType errorType;
}
