package com.FinControll.financecontrol.controller;

import com.FinControll.financecontrol.dto.UserResponseDTO;
import com.FinControll.financecontrol.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Me", description = "Dados do usuário autenticado")
public class MeController {

    private final UserService userService;

    public MeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @Operation(summary = "Retorna o usuário autenticado")
    public UserResponseDTO me(Authentication authentication) {
        String email = authentication.getName();
        return userService.findByEmail(email);
    }
}