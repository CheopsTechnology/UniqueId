package com.cheops.UniqueID.Service;

import com.cheops.UniqueID.Data.User;
import com.cheops.UniqueID.Interfacing.OutputUserDto;
import com.cheops.UniqueID.Interfacing.UserAuthenticationDto;
import com.cheops.UniqueID.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private UserRepository userRepository;
    private static String FC_CREATE_EMPLOYEE = "FC_Create_Employee";
    private static String FC_SEARCH_EMPLOYEE = "FC_Search_Employee";
    private static String FC_UPDATE_EMPLOYEE = "FC_Update_Employee";
    private static String FC_MANAGE_ALIAS = "FC_Manage_Alias";
    private static String FC_NEW_USER = "FC_New_User";
    private static String FC_IMPORT_EMPLOYEES = "FC_Import_Employee";

    @Autowired
    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public OutputUserDto createNewUser(User user){
        //Validate if a user exits with the same userName
        Optional<User> userByName = userRepository.findUserByName(user.getUserName());
        if(userByName.isPresent()){
            return new OutputUserDto(user.getUserName(), true, "A user with this username already exists");
        }

        //Encrypt the password
        String newPassword = SecurityService.hash(user.getPassword());
        user.setPassword(newPassword);
        try{
            userRepository.createNew(user);
            return new OutputUserDto(user.getUserName(), false, "");
        } catch (Exception ex){
            return new OutputUserDto(user.getUserName(), true, ex.getMessage());
        }
    }

    public UserAuthenticationDto authenticateUser(User user){
        Optional<User> optionalUser = userRepository.findUserByName(user.getUserName());
        if(optionalUser.isPresent()){
            User userDb = optionalUser.get();
            boolean isAuthenticated = SecurityService.isExpectedPassword(user.getPassword(), userDb.getPassword());
            if(isAuthenticated){
                List<String> functionalityCodes = createFunctionalityCodesForUser(userDb);
                return new UserAuthenticationDto(true, functionalityCodes);
            }
        }
        return new UserAuthenticationDto(false, new ArrayList<>());
    }

    private List<String> createFunctionalityCodesForUser(User user) {
        List<String> functionalityCodes = new ArrayList<>();
        addFunctionalityCodeBasedOnFlag(functionalityCodes, user.getCanCreateEmployee(), FC_CREATE_EMPLOYEE);
        addFunctionalityCodeBasedOnFlag(functionalityCodes, user.getCanSearchEmployee(), FC_SEARCH_EMPLOYEE);
        addFunctionalityCodeBasedOnFlag(functionalityCodes, user.getCanUpdateEmployee(), FC_UPDATE_EMPLOYEE);
        addFunctionalityCodeBasedOnFlag(functionalityCodes, user.getCanManageAlias(), FC_MANAGE_ALIAS);
        addFunctionalityCodeBasedOnFlag(functionalityCodes, user.getCanCreateNewUser(), FC_NEW_USER);
        addFunctionalityCodeBasedOnFlag(functionalityCodes, user.getCanImportEmployees(), FC_IMPORT_EMPLOYEES);
        return functionalityCodes;
    }

    private void addFunctionalityCodeBasedOnFlag(List<String> functionalityCodes, Boolean hasAccessTo, String functionalityCode) {
        if(hasAccessTo!=null && hasAccessTo){
            functionalityCodes.add(functionalityCode);
        }
    }
}
