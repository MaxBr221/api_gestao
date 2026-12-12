package com.MaxBr221.GitHub.service;

import com.MaxBr221.GitHub.config.infra.TokenService;
import com.MaxBr221.GitHub.dtos.authDTO.CadastroDTO;
import com.MaxBr221.GitHub.dtos.authDTO.DadosTokenJWT;
import com.MaxBr221.GitHub.dtos.authDTO.Login;
import com.MaxBr221.GitHub.dtos.entitysDTO.ProprietarioResponseDTO;
import com.MaxBr221.GitHub.exception.EventFullException;
import com.MaxBr221.GitHub.exception.UnauthorizedException;
import com.MaxBr221.GitHub.model.Proprietario;
import com.MaxBr221.GitHub.model.Role;
import com.MaxBr221.GitHub.model.Tenant;
import com.MaxBr221.GitHub.repository.ProprietarioRepository;
import com.MaxBr221.GitHub.repository.TenantRepository;
import com.MaxBr221.GitHub.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final ProprietarioRepository proprietarioRepository;
    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final TenantRepository tenantRepository;

    @Transactional
    public ProprietarioResponseDTO cadastrarProprietario(CadastroDTO cadastroDTO) {
        if (proprietarioRepository.existsByLogin(cadastroDTO.login())) {
            throw new EventFullException("Proprietário já cadastrado!");
        }
        String senhaCriptografada = passwordEncoder.encode(cadastroDTO.senha());
        Tenant tenant = new Tenant();
        Proprietario novoProprietario = new Proprietario(cadastroDTO.nome(), cadastroDTO.login(), senhaCriptografada, cadastroDTO.telefone(), Role.ADMIN);
        tenant.setNome(novoProprietario.getNome());
        tenantRepository.save(tenant);
        Long tenantId = tenant.getId();
        novoProprietario.setTenantId(tenantId);
        proprietarioRepository.save(novoProprietario);
        return new ProprietarioResponseDTO(novoProprietario);
    }
    @Transactional
    public DadosTokenJWT login(Login login){
        try{
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            login.login(),
                            login.senha()
                    )
            );
            Proprietario proprietario = (Proprietario) authentication.getPrincipal();
            return tokenService.createToken(proprietario);
        }catch (BadCredentialsException e){
            throw new UnauthorizedException("Login ou senha inválidos.");
        }

    }
}
