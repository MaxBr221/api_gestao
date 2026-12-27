package com.MaxBr221.GitHub.model;

import com.MaxBr221.GitHub.dtos.authDTO.CadastroDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.Collection;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SQLDelete(sql = "UPDATE proprietario SET ativo = false WHERE id = ?")
@SQLRestriction("ativo = true")
public class Proprietario implements UserDetails {
    //admin
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nome;
    @Column(nullable = false)
    private String login;
    @Column(nullable = false)
    private String senha;
    private String telefone;
    @Enumerated(EnumType.STRING)
    private Role role;
    @Column(nullable = false)
    private Long tenantId;

    private boolean ativo = true;


    public Proprietario(CadastroDTO cadastroDTO){
        BeanUtils.copyProperties(cadastroDTO, this);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (this.role == Role.BARBEIRO) {
            return List.of(new SimpleGrantedAuthority("ROLE_BARBEIRO"));
        }
        return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    @Override
    public boolean isEnabled() {
        return this.ativo;
    }

    public Proprietario(String nome, String login, String senha, String telefone, Role role) {
        this.nome = nome;
        this.login = login;
        this.senha = senha;
        this.telefone = telefone;
        this.role = role;
    }

    @Override
    public @Nullable String getPassword() {
        return senha;
    }

    @Override
    public String getUsername() {
        return login;
    }
}
