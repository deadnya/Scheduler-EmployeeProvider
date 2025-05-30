package com.example.service.controller;

import checkpoint3.common.api.Employee;
import checkpoint3.common.api.EmployeeApi;
import checkpoint3.common.api.EmployeePost201Response;
import checkpoint3.common.api.EmployeeRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.NativeWebRequest;

import java.util.Optional;

@RestController
public class EmployeeController implements EmployeeApi {
    @Override
    public Optional<NativeWebRequest> getRequest() {
        return EmployeeApi.super.getRequest();
    }

    @Override
    public ResponseEntity<Employee> employeeIdGet(String id) {
        return EmployeeApi.super.employeeIdGet(id);
    }

    @Override
    public ResponseEntity<String> employeeIdHtmlGet(String id) {
        return EmployeeApi.super.employeeIdHtmlGet(id);
    }

    @Override
    public ResponseEntity<EmployeePost201Response> employeePost(@jakarta.validation.Valid EmployeeRequest employeeRequest) {
        return EmployeeApi.super.employeePost(employeeRequest);
    }
}
