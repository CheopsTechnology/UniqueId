package com.cheops.UniqueID.Data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class User {
    private String userName;
    private String password;
    private Boolean canCreateEmployee;
    private Boolean canSearchEmployee;
    private Boolean canUpdateEmployee;
    private Boolean canManageAlias;
    private Boolean canCreateNewUser;
    private Boolean canImportEmployees;
}
