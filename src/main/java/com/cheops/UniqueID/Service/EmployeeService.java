package com.cheops.UniqueID.Service;

import com.cheops.UniqueID.Data.Employee;
import com.cheops.UniqueID.Data.EmployeeAlias;
import com.cheops.UniqueID.Interfacing.ErrorType;
import com.cheops.UniqueID.Interfacing.InputEmployeeDto;
import com.cheops.UniqueID.Interfacing.OutputEmployeeDto;
import com.cheops.UniqueID.Interfacing.SearchEmployeeDto;
import com.cheops.UniqueID.Repositories.EmployeeAliasRepository;
import com.cheops.UniqueID.Repositories.EmployeeRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {
    private EmployeeRepository employeeRepo;
    private EmployeeAliasRepository employeeAliasRepository;

    @Autowired
    public EmployeeService (EmployeeRepository employeeRepo,
                            EmployeeAliasRepository employeeAliasRepository){
        this.employeeRepo = employeeRepo;
        this.employeeAliasRepository = employeeAliasRepository;
    }

    public OutputEmployeeDto handleEmployeeCreation (InputEmployeeDto inputDto, boolean shouldValidateDuplicates){
        String employeeName = inputDto.getFirstName() + " " + inputDto.getLastName();
        //Creation of the employee number
        String letterCombination = createLetterCombinationForNo(inputDto);
        Optional<List<Employee>> employeesByLetterCombination = employeeRepo.findEmployeesByLetterCombination(letterCombination);
        String numberCombination = createNumberCombination(employeesByLetterCombination);
        String employeeNo = letterCombination + "-" + numberCombination;

        //Create a message if the employee already exists
        if(employeesByLetterCombination.isPresent() && shouldValidateDuplicates){
            boolean alreadyExists = validateIfEmployeeExists(inputDto, employeesByLetterCombination.get());
            if(alreadyExists){
                return new OutputEmployeeDto(employeeName, employeeNo, true, "The employee already exists",ErrorType.DUPLICATE);
            }
        }

        //Save the employee in the database
        Employee employee = transformDtoToEmployee(inputDto, employeeNo);
        try{
            employeeRepo.createNew(employee);
        } catch (Exception ex){
            return new OutputEmployeeDto(employeeName, employeeNo, true, "Something went wrong when inserting the employee", ErrorType.BLOCKING);
        }
        return new OutputEmployeeDto(employeeName, employeeNo, false, "", ErrorType.BLOCKING);
    }

    public List<OutputEmployeeDto> handleEmployeesCreation (List<InputEmployeeDto> inputDtos, boolean shouldValidateDuplicates){
        List<OutputEmployeeDto> outputDtos = new ArrayList<>();
        for(InputEmployeeDto dto : inputDtos){
            OutputEmployeeDto outputDto = handleEmployeeCreation(dto, shouldValidateDuplicates);
            outputDtos.add(outputDto);
        }
        return outputDtos;
    }

    public List<Employee> findEmployees(SearchEmployeeDto dto){
        List<Employee> employeeBasedOnNameAndNo = employeeRepo.findEmployeeBasedOnNameAndNo(dto.getEmployeeNo(), dto.getFirstName(), dto.getLastName());
        return employeeBasedOnNameAndNo;
    }

    public Optional<Employee> findEmployeeByNo(String no){
        return employeeRepo.findEmployeeByNo(no);
    }

    public OutputEmployeeDto updateEmployee(Employee employee){
        String employeeName = employee.getFirstName() + " " + employee.getLastName();
        OutputEmployeeDto dto;
        try{
            employeeRepo.updateEmployee(employee);
            return new OutputEmployeeDto(employeeName, employee.getNo(), false, "", ErrorType.NONE);
        } catch (Exception ex){
            return new OutputEmployeeDto(employeeName, employee.getNo(), true, ex.getMessage(), ErrorType.BLOCKING);
        }
    }

    public List<EmployeeAlias> findEmployeeAliases(String no){
        return employeeAliasRepository.findAllAliases(no);
    }

    public OutputEmployeeDto createNewAlias(EmployeeAlias alias) {
        OutputEmployeeDto dto;
        try{
            //Always make the employee no upper case
            String employeeNo = alias.getEmployeeNo();
            String letterCombination = employeeNo.substring(0,3);
            for(char ch : letterCombination.toCharArray()){
                if(Character.isLowerCase(ch)){
                    employeeNo = employeeNo.replace(ch, Character. toUpperCase(ch));
                }
            }
            alias.setEmployeeNo(employeeNo);
            employeeAliasRepository.createNewAlias(alias);
            dto = new OutputEmployeeDto("", alias.getEmployeeNo(), false, "", ErrorType.NONE);
        } catch(Exception ex){
            dto = new OutputEmployeeDto("", alias.getEmployeeNo(), true, ex.getMessage(), ErrorType.BLOCKING);
        }
        return dto;
    }

    private Employee transformDtoToEmployee(InputEmployeeDto inputDto, String employeeNo) {
        return new Employee(
                inputDto.getEmployeeType(),
                inputDto.getFirstName(),
                inputDto.getLastName(),
                inputDto.getCompanyName(),
                inputDto.getInServiceDate(),
                employeeNo,
                new java.sql.Date(new java.util.Date().getTime()));
    }

    private String createNumberCombination(Optional<List<Employee>> employeesByLetterCombination) {
        if(employeesByLetterCombination.isPresent()){
            List<Employee> employees = employeesByLetterCombination.get();
            int maxNumberUsed = 1;
            for(Employee emp : employees){
                String number = emp.getNo().substring(4,7);
                int i = Integer.parseInt(number);
                if(i>maxNumberUsed){
                    maxNumberUsed = i;
                }
            }
            maxNumberUsed++;
            String padded = String.format("%03d" , maxNumberUsed);
            return padded;
        }
        return "001";
    }

    private String createLetterCombinationForNo(InputEmployeeDto inputDto) {
        char firstLetter = inputDto.getFirstName().charAt(0);
        char secondLetter, thirdLetter;

        if(inputDto.getLastName().contains(" ")){
            String[] splited = inputDto.getLastName(). split("\\s+");
            secondLetter = splited[0].charAt(0);
            thirdLetter = splited[1].charAt(0);
        } else {
            secondLetter = inputDto.getLastName().charAt(0);
            thirdLetter = inputDto.getLastName().charAt(1);
        }

        String letterCombination = (firstLetter + "" + secondLetter + "" + thirdLetter).toUpperCase();
        return StringUtils.stripAccents(letterCombination);
    }

    private boolean validateIfEmployeeExists(InputEmployeeDto inputDto, List<Employee> employees) {
        for(Employee employee: employees){
            boolean isFirstNameEqual = validateEquals(inputDto.getFirstName(), employee.getFirstName());
            boolean isLastNameEqual = validateEquals(inputDto.getLastName(), employee.getLastName());
            boolean isFirstNameEqualsWithoutSigns = validateEqualsWithoutSpecialSigns(inputDto.getFirstName(), employee.getFirstName());
            boolean isLastNameEqualsWithoutSigns = validateEqualsWithoutSpecialSigns(inputDto.getLastName(), employee.getLastName());

            if((isFirstNameEqual && isLastNameEqual) || (isFirstNameEqualsWithoutSigns && isLastNameEqualsWithoutSigns)){
                return true;
            }
        }
        return false;
    }

    private boolean validateEquals(String value1, String value2) {
        return value1.toLowerCase().equals(value2.toLowerCase());
    }

    private boolean validateEqualsWithoutSpecialSigns(String value1, String value2) {
        return StringUtils.stripAccents(value1.toLowerCase()).equals(StringUtils.stripAccents(value2.toLowerCase()));
    }
}
