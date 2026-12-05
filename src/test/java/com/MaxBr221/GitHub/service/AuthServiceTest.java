package com.MaxBr221.GitHub.service;

import com.MaxBr221.GitHub.config.infra.TokenService;
import com.MaxBr221.GitHub.dtos.authDTO.CadastroDTO;
import com.MaxBr221.GitHub.exception.EventFullException;
import com.MaxBr221.GitHub.model.Proprietario;
import com.MaxBr221.GitHub.repository.ProprietarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {

    @Mock
    private ProprietarioRepository proprietarioRepository;

    @Mock
    private TokenService tokenService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Autowired
    @InjectMocks
    AuthService authService;

    @BeforeEach
    void setUp(){
        MockitoAnnotations.initMocks(this);
    }
    @Test
    @DisplayName("Mostrar caso de sucesso no cadastro de proprietario")
    void cadastrarProprietarioCaso1() {
        String login = "maxsuel@gmail";
        CadastroDTO cadastroDTO = new CadastroDTO("Maxsuel",login , "11", "63333333");

        when(proprietarioRepository.existsByLogin(login)).thenReturn(false);

        authService.cadastrarProprietario(cadastroDTO);
        verify(proprietarioRepository).save(any(Proprietario.class));

    }
    @Test
    @DisplayName("Mostrar caso de erro no cadastro de proprietario")
    void cadastrarProprietarioCaso2() {
        String login = "maxsuel@gmail";
        CadastroDTO cadastroDTO = new CadastroDTO("Maxsuel",login , "11", "63333333");

        when(proprietarioRepository.existsByLogin(login)).thenReturn(true);

        assertThrows(EventFullException.class, () -> authService.cadastrarProprietario(cadastroDTO)
        );
        verify(proprietarioRepository, never()).save(any(Proprietario.class));

    }
    @Test
    void loginCase1() {
        String login = "maxsuel@gmail";
        String senha = "11";
        
    }

    @Test
    void loginCase2() {
    }
}