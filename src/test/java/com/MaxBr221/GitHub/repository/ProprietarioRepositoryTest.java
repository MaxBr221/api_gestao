package com.MaxBr221.GitHub.repository;

import com.MaxBr221.GitHub.dtos.authDTO.CadastroDTO;
import com.MaxBr221.GitHub.model.Proprietario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import java.util.Optional;

@DataJpaTest(properties = {
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.generate-ddl=true",
        "spring.flyway.enabled=false"
})
@ActiveProfiles("test")
@ImportAutoConfiguration(exclude = FlywayAutoConfiguration.class)
class ProprietarioRepositoryTest {
    @Autowired
    EntityManager entityManager;
    @Autowired
    ProprietarioRepository proprietarioRepository;

    @Test
    @DisplayName("Mostrar caso de sucesso!")
    void findByLoginCase1() {
        String login = "maxsuel@gmail.com";
        CadastroDTO newProprietario = new CadastroDTO("Maxsuel",login , "11", "83222222");
        this.createrUser(newProprietario);
        Optional<Proprietario> resultado = this.proprietarioRepository.findByLogin(login);
        assertThat(resultado.isPresent()).isTrue();
    }
    @Test
    @DisplayName("Mostrar caso de não encontrar proprietario!")
    void findByLoginCase2() {
        String login = "maxsuel@gmail.com";
        CadastroDTO newProprietario = new CadastroDTO("Maxsuel",login , "11", "83222222");
        Optional<Proprietario> resultado = this.proprietarioRepository.findByLogin(login);
        assertThat(resultado.isEmpty()).isTrue();
    }


    private Proprietario createrUser(CadastroDTO dto){
        Proprietario newProprietario = new Proprietario(dto);
        newProprietario.setTenantId(10L);
        this.entityManager.persist(newProprietario);
        return newProprietario;
    }

}