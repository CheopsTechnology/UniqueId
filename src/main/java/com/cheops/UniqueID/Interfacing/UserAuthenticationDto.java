package com.cheops.UniqueID.Interfacing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class UserAuthenticationDto {
    private Boolean isAuthenticated;
    private List<String> functionalityCodes;
}
