package com.easyinventory.auth.api.controller;

import com.easyinventory.auth.api.dto.LoginRequest;
import com.easyinventory.auth.api.dto.LoginResponse;
import com.easyinventory.auth.application.command.AutenticarUsuarioCommand;
import com.easyinventory.auth.application.mapper.UsuarioMapper;
import com.easyinventory.auth.application.result.ResultadoAutenticacao;
import com.easyinventory.auth.application.usecase.AutenticarUsuarioUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AutenticarUsuarioUseCase autenticarUsuarioUseCase;
    private final UsuarioMapper usuarioMapper;

    public AuthController(
            AutenticarUsuarioUseCase autenticarUsuarioUseCase,
            UsuarioMapper usuarioMapper
    ) {
        this.autenticarUsuarioUseCase = autenticarUsuarioUseCase;
        this.usuarioMapper = usuarioMapper;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        AutenticarUsuarioCommand command = usuarioMapper.toCommand(request);
        ResultadoAutenticacao resultado = autenticarUsuarioUseCase.executar(command);
        return ResponseEntity.ok(usuarioMapper.toLoginResponse(resultado));
    }
}
