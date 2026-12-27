package com.MaxBr221.GitHub.service;

import com.MaxBr221.GitHub.config.infra.TokenService;
import com.MaxBr221.GitHub.dtos.authDTO.CadastroDTO;
import com.MaxBr221.GitHub.dtos.authDTO.DadosTokenJWT;
import com.MaxBr221.GitHub.dtos.authDTO.Login;
import com.MaxBr221.GitHub.exception.EventFullException;
import com.MaxBr221.GitHub.exception.UnauthorizedException;
import com.MaxBr221.GitHub.model.Proprietario;
import com.MaxBr221.GitHub.model.Tenant;
import com.MaxBr221.GitHub.repository.ProprietarioRepository;
import com.MaxBr221.GitHub.repository.TenantRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private ProprietarioRepository proprietarioRepository;

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private TokenService tokenService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Mostrar caso de sucesso no cadastro de proprietario")
    void cadastrarProprietarioCaso1() {
        String login = "maxsuel@gmail";
        CadastroDTO cadastroDTO = new CadastroDTO("Maxsuel", login, "11", "63333333");

        when(proprietarioRepository.existsByLogin(login)).thenReturn(false);
        when(passwordEncoder.encode("11")).thenReturn("hashed-password");
        when(tenantRepository.save(any(Tenant.class))).thenAnswer(invocation -> {
            Tenant tenant = invocation.getArgument(0);
            tenant.setId(1L);
            return tenant;
        });

        authService.cadastrarProprietario(cadastroDTO);

        verify(tenantRepository).save(any(Tenant.class));
        verify(proprietarioRepository).save(any(Proprietario.class));
    }

    @Test
    @DisplayName("Mostrar caso de erro no cadastro de proprietario")
    void cadastrarProprietarioCaso2() {
        String login = "maxsuel@gmail";
        CadastroDTO cadastroDTO = new CadastroDTO("Maxsuel", login, "11", "63333333");

        when(proprietarioRepository.existsByLogin(login)).thenReturn(true);

        assertThrows(EventFullException.class, () -> authService.cadastrarProprietario(cadastroDTO));
        verify(proprietarioRepository, never()).save(any(Proprietario.class));
    }

    @Test
    @DisplayName("Deve autenticar usuário com credenciais válidas")
    void loginCase1() {
        Login login = new Login("maxsuel@gmail", "11");

        Proprietario proprietario = new Proprietario();
        DadosTokenJWT dadosTokenJWT = new DadosTokenJWT("addd-2302-2222", 10L);

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        proprietario,
                        null,
                        List.of()
                );

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);
        when(tokenService.createToken(any(Proprietario.class))).thenReturn(dadosTokenJWT);

        var resultado = authService.login(login);

        verify(authenticationManager).authenticate(any(Authentication.class));
        assertNotNull(resultado);
    }

    @Test
    @DisplayName("Não deve autenticar usuário com senha incorreta")
    void loginCase2() {
        Login login = new Login("maxsuel@gmail", "11");

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Login ou senha incorreta!"));

        assertThrows(UnauthorizedException.class, () -> authService.login(login));

        verify(tokenService, never()).createToken(any());
    }
}