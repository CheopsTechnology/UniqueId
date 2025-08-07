package com.cheops.UniqueID.Components;

import com.cheops.UniqueID.Interfacing.ErrorType;
import com.cheops.UniqueID.Interfacing.InputEmployeeDto;
import com.cheops.UniqueID.Interfacing.OutputEmployeeDto;
import com.cheops.UniqueID.Service.EmployeeService;
import com.opencsv.CSVReader;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.FileReader;
import java.util.*;
import java.sql.Date;
import java.util.stream.Collectors;

public class ImportEmployeesForm extends GeneralFrom{
    private EmployeeService employeeService;

    public ImportEmployeesForm(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Override
    void addUIControls(GridPane gridPane) {
        createHeader(gridPane, "Import Employees from Excel Sheet");

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open file");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("CSV files (*.csv)", "*.csv")
        );

        FileChooser freelancerFileChooser = new FileChooser();
        freelancerFileChooser.setTitle("Open file");
        freelancerFileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("CSV files (*.csv)", "*.csv")
        );

        Button openButton = createButton(gridPane, 1, "Employees", 3, 0);
        Button openFreelancerButton = createButton(gridPane, 2, "Freelancer", 3, 0);
        openButton.setOnAction(
                new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(final ActionEvent e) {
                        File file = fileChooser.showOpenDialog(gridPane.getScene().getWindow());
                        try{
                            List<List<String>> records = new ArrayList<List<String>>();
                            try (CSVReader csvReader = new CSVReader(new FileReader(file))) {
                                String[] values = null;
                                while ((values = csvReader.readNext()) != null) {
                                    records.add(Arrays.asList(values));
                                }
                            }
                            List<InputEmployeeDto> dtos = convertRecordsToDtos(records, gridPane);
                            if(!dtos.isEmpty()){
                                List<InputEmployeeDto> emptyInServiceDates = dtos.stream().filter(dto -> dto.getInServiceDate() == null)
                                        .collect(Collectors.toList());
                                List<InputEmployeeDto> sortedDtos = dtos.stream().filter(dto -> dto.getInServiceDate() != null)
                                        .sorted(Comparator.comparing(InputEmployeeDto::getInServiceDate))
                                        .collect(Collectors.toList());
                                sortedDtos.addAll(emptyInServiceDates);
                                List<OutputEmployeeDto> outputDtos = employeeService.handleEmployeesCreation(sortedDtos, true);
                                handleEmployeeCreationOutPut(outputDtos, gridPane, sortedDtos);
                            }
                        } catch(Exception ex){
                            Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                                    "Import failure", "Something went wrong during the import: "  + ex.getMessage());
                            alert1.show();
                        }
                    }
        });

        openFreelancerButton.setOnAction(
                new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(final ActionEvent e) {
                        File file = fileChooser.showOpenDialog(gridPane.getScene().getWindow());
                        try{
                            List<List<String>> records = new ArrayList<List<String>>();
                            try (CSVReader csvReader = new CSVReader(new FileReader(file))) {
                                String[] values = null;
                                while ((values = csvReader.readNext()) != null) {
                                    records.add(Arrays.asList(values));
                                }
                            }
                            List<InputEmployeeDto> dtos = convertFreelancerRecordsToDtos(records);
                            if(!dtos.isEmpty()){
                                List<OutputEmployeeDto> outputDtos = employeeService.handleEmployeesCreation(dtos, true);
                                handleEmployeeCreationOutPut(outputDtos, gridPane, dtos);
                            }
                        } catch(Exception ex){
                            Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                                    "Import failure", "Something went wrong during the import");
                            alert1.show();
                        }
                    }
                });
    }

    private List<InputEmployeeDto> convertRecordsToDtos(List<List<String>> records, GridPane gridPane) {
        List<InputEmployeeDto> dtos = new ArrayList<>();
        records.remove(0);
        for(List<String> record : records){
            try{
                InputEmployeeDto dto = new InputEmployeeDto();
                dto.setEmployeeType(GeneralFrom.EMPLOYEE);
                dto.setFirstName(record.get(1));
                dto.setLastName(record.get(2));
                String strDate = record.get(3);
                if(strDate!=null && !StringUtils.isEmpty(strDate)){
                    strDate = strDate.substring(0,10);
                    Date date=Date.valueOf(strDate);
                    dto.setInServiceDate(date);
                }
                dtos.add(dto);
            } catch (Exception ex){
                Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                        "Import failure", "Something went wrong during the following record: " + record.toString() + " " + ex.getCause());
                alert1.show();
                return new ArrayList<>();
            }
        }
        return dtos;
    }

    private List<InputEmployeeDto> convertFreelancerRecordsToDtos(List<List<String>> records) {
        List<InputEmployeeDto> dtos = new ArrayList<>();
        records.remove(0);
        for(List<String> record : records){
            InputEmployeeDto dto = new InputEmployeeDto();
            dto.setEmployeeType(GeneralFrom.FREELANCER);
            dto.setFirstName(record.get(1));
            dto.setLastName(record.get(2));
            dto.setCompanyName(record.get(3));

            dtos.add(dto);
        }
        return dtos;
    }

    private void handleEmployeeCreationOutPut(List<OutputEmployeeDto> outputDtos, GridPane gridPane, List<InputEmployeeDto> dtos) {
        List<OutputEmployeeDto> errorDtos = new ArrayList<>();
        String message = "An issue occurred while importing the following employees: ";
        for(OutputEmployeeDto dto : outputDtos){
            if(dto.isHasError()){
                if(ErrorType.DUPLICATE.equals(dto.getErrorType())){
                    Alert confirmationAlert = createAlert(Alert.AlertType.CONFIRMATION, gridPane.getScene().getWindow(),
                            "Creation failed", "An employee already exists with the name " + dto.getName() + " . Do you want to create a new employee?");
                    Optional<ButtonType> result = confirmationAlert.showAndWait();
                    if (result.get() == ButtonType.OK){
                        InputEmployeeDto inputDto = findInputDto(dtos, dto);
                        if(inputDto.getLastName() != null){
                            OutputEmployeeDto secondOutputDto = employeeService.handleEmployeeCreation(inputDto, false);
                            if(secondOutputDto.isHasError()){
                                message += dto.getErrorMessage() + ", ";
                                errorDtos.add(dto);
                            }
                        }
                    } else {
                        confirmationAlert.close();
                    }
                } else {
                    message += dto.getErrorMessage() + ", ";
                    errorDtos.add(dto);
                }
            }
        }

        if(errorDtos.isEmpty()){
            Alert alert1 = createAlert(Alert.AlertType.INFORMATION, gridPane.getScene().getWindow(),
                    "Imported successfully", "The Excel file is imported successfully");
            alert1.show();
        } else {
            Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(), "Import failed",message);
            alert1.show();
        }
    }

    private InputEmployeeDto findInputDto(List<InputEmployeeDto> dtos, OutputEmployeeDto outputDtos) {
        for(InputEmployeeDto dto : dtos){
            String name = dto.getFirstName() + " " + dto.getLastName();
            if(name.equals(outputDtos.getName())){
                return dto;
            }
        }
        return new InputEmployeeDto();
    }
}
