package com.example.service.controller;

import checkpoint3.common.api.EmployeeApi;
import checkpoint3.common.api.UserDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmployeeController implements EmployeeApi {

    @Override
    public ResponseEntity<UserDTO> employeeIdGet(String id) {
        return EmployeeApi.super.employeeIdGet(id);
    }

    @Override
    public ResponseEntity<String> employeeIdHtmlGet(String id) {
        return EmployeeApi.super.employeeIdHtmlGet(id);
    }

    @Override
    public ResponseEntity<UserDTO> employeePost(@Valid UserDTO userDTO) {
        return EmployeeApi.super.employeePost(userDTO);
    }
}
