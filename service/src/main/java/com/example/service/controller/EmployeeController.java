package com.example.service.controller;

import checkpoint3.common.api.CreateResponseDTO;
import checkpoint3.common.api.EmployeeApi;
import checkpoint3.common.api.UserCreateDTO;
import checkpoint3.common.api.UserDTO;
import com.example.service.component.HTMLGenerationService;
import com.example.service.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EmployeeController implements EmployeeApi {

    private final UserService userService;
    private final HTMLGenerationService htmlGenerationService;

    @Override
    public ResponseEntity<UserDTO> employeeIdGet(String id) {
        return ResponseEntity.ok(userService.findByID(id));
    }

    @Override
    public ResponseEntity<String> employeeIdHtmlGet(String id) {
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(htmlGenerationService.getUserDataPage(userService.findByID(id)));
    }

    @Override
    public ResponseEntity<CreateResponseDTO> employeePost(@Valid UserCreateDTO userCreateDTO) {
        return ResponseEntity.ok(userService.createUser(userCreateDTO));
    }
}
