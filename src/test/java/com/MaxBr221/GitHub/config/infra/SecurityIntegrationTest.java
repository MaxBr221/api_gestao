package com.MaxBr221.GitHub.config.infra;

import com.MaxBr221.GitHub.ai.service.ChatService;
import com.MaxBr221.GitHub.model.Proprietario;
import com.MaxBr221.GitHub.model.Role;
import com.MaxBr221.GitHub.repository.DespesaRepository;
import com.MaxBr221.GitHub.repository.ProprietarioRepository;
import com.MaxBr221.GitHub.repository.TenantRepository;
import com.MaxBr221.GitHub.tenant.TenantContext;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    private static final String VERCEL_ORIGIN = "https://gestao-front-eight.vercel.app";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProprietarioRepository proprietarioRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private DespesaRepository despesaRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private ChatService chatService;

    @Value("${api.security.token.secret}")
    private String jwtSecret;

    @BeforeEach
    void cleanDatabase() {
        despesaRepository.deleteAll();
        proprietarioRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @Test
    @DisplayName("Fluxo completo /auth/cadastro -> /auth/login -> POST /despesas e POST /api/chat com sequências desalinhadas")
    void shouldCompleteFullAuthFlowWhenProprietarioSequenceIsAheadOfTenantSequence() throws Exception {
        // Pré-popula proprietarios sem criar registros em tenant (exatamente como nas migrations V1..V9 antes da V10)
        Proprietario legado = new Proprietario("Legado", "legado@gestao.com", passwordEncoder.encode("123"), "111", Role.ADMIN);
        legado.setTenantId(1L);
        proprietarioRepository.save(legado);

        String cadastroJson = """
                {
                  "nome": "Barbearia Render",
                  "login": "render@gestao.com",
                  "senha": "senhaForte123",
                  "telefone": "83988887777"
                }
                """;

        mockMvc.perform(post("/auth/cadastro")
                        .header("Origin", VERCEL_ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cadastroJson))
                .andExpect(status().isCreated());

        Proprietario cadastrado = proprietarioRepository.findByLogin("render@gestao.com").orElseThrow();
        assertThat(cadastrado.getId()).isNotEqualTo(cadastrado.getTenantId());

        String loginResult = mockMvc.perform(post("/auth/login")
                        .header("Origin", VERCEL_ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"render@gestao.com\",\"senha\":\"senhaForte123\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonNode = new ObjectMapper().readTree(loginResult);
        String token = jsonNode.get("token").asText();

        String despesaJson = """
                {
                  "descricao": "Internet Fibra",
                  "valor": 99.90,
                  "data": "%s",
                  "categoria": "INTERNET",
                  "observacao": "Plano mensal"
                }
                """.formatted(LocalDate.now());

        mockMvc.perform(post("/despesas")
                        .header("Origin", VERCEL_ORIGIN)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(despesaJson))
                .andExpect(status().isCreated());

        when(chatService.conversar(anyString())).thenReturn("Tudo certo no chat!");

        mockMvc.perform(post("/api/chat")
                        .header("Origin", VERCEL_ORIGIN)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pergunta\":\"Resumo do mês\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resposta").value("Tudo certo no chat!"));
    }

    @Test
    @DisplayName("Deve autenticar POST /despesas e POST /api/chat mesmo quando proprietario.id difere de proprietario.tenantId")
    void shouldAuthenticateRequestsWhenProprietarioIdDiffersFromTenantId() throws Exception {
        // Simula o cenário real do banco no Render: proprietario pré-existente ocupa id inicial,
        // enquanto novo usuário cadastrado após V10 possui id != tenantId (ex.: id=2+, tenantId=1).
        Proprietario outroProprietario = new Proprietario(
                "Antigo",
                "antigo@gestao.com",
                passwordEncoder.encode("123456"),
                "83999990001",
                Role.ADMIN
        );
        outroProprietario.setTenantId(99L);
        outroProprietario = proprietarioRepository.save(outroProprietario);

        Proprietario proprietarioAtual = new Proprietario(
                "Novo Dono",
                "novo@gestao.com",
                passwordEncoder.encode("123456"),
                "83999990002",
                Role.ADMIN
        );
        proprietarioAtual.setTenantId(outroProprietario.getId()); // tenantId (1) != proprietarioAtual.id (2)
        proprietarioAtual = proprietarioRepository.save(proprietarioAtual);

        assertThat(proprietarioAtual.getId()).isNotEqualTo(proprietarioAtual.getTenantId());

        String jwt = tokenService.createToken(proprietarioAtual).token();

        String despesaJson = """
                {
                  "descricao": "Conta de energia",
                  "valor": 150.00,
                  "data": "%s",
                  "categoria": "ENERGIA",
                  "observacao": "Referente ao mês atual"
                }
                """.formatted(LocalDate.now());

        mockMvc.perform(post("/despesas")
                        .header("Origin", VERCEL_ORIGIN)
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(despesaJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Access-Control-Allow-Origin", VERCEL_ORIGIN));

        // Garante isolamento multi-tenant: a despesa foi gravada no proprietarioAtual (e não no outroProprietario cujo id == tenantId!)
        assertThat(despesaRepository.findAllByProprietarioId(proprietarioAtual.getId())).hasSize(1);
        assertThat(despesaRepository.findAllByProprietarioId(outroProprietario.getId())).isEmpty();

        AtomicReference<Long> tenantNoChat = new AtomicReference<>();
        when(chatService.conversar(anyString())).thenAnswer(invocation -> {
            tenantNoChat.set(TenantContext.getTenantId());
            return "Seu faturamento hoje é R$ 0,00.";
        });

        mockMvc.perform(post("/api/chat")
                        .header("Origin", VERCEL_ORIGIN)
                        .header("Authorization", "Bearer " + jwt)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pergunta\":\"Qual meu faturamento de hoje?\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", VERCEL_ORIGIN))
                .andExpect(jsonPath("$.resposta").value("Seu faturamento hoje é R$ 0,00."));

        assertThat(tenantNoChat.get()).isEqualTo(proprietarioAtual.getId());
    }

    @Test
    @DisplayName("Deve aceitar tokens legados já emitidos onde a claim tenantId continha proprietario.id")
    void shouldAcceptLegacyTokensWithProprietarioIdInTenantIdClaim() throws Exception {
        Proprietario p1 = new Proprietario("P1", "p1@gestao.com", passwordEncoder.encode("123"), "111", Role.ADMIN);
        p1.setTenantId(50L);
        proprietarioRepository.save(p1);

        Proprietario p2 = new Proprietario("P2", "p2@gestao.com", passwordEncoder.encode("123"), "222", Role.ADMIN);
        p2.setTenantId(1L);
        p2 = proprietarioRepository.save(p2);

        assertThat(p2.getId()).isNotEqualTo(p2.getTenantId());

        // Token no formato antigo (sem claim proprietarioId, e com proprietario.getId() dentro de tenantId)
        String legacyToken = JWT.create()
                .withIssuer("api-gestao")
                .withSubject(p2.getLogin())
                .withClaim("name", p2.getNome())
                .withClaim("tenantId", p2.getId())
                .withExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .sign(Algorithm.HMAC256(jwtSecret));

        mockMvc.perform(get("/despesas")
                        .header("Origin", VERCEL_ORIGIN)
                        .header("Authorization", "Bearer " + legacyToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", VERCEL_ORIGIN));
    }

    @Test
    @DisplayName("Deve retornar 401 Unauthorized com JSON (e não 403 vazio) quando token for inválido ou ausente")
    void shouldReturn401JsonWhenTokenIsMissingOrInvalid() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .header("Origin", VERCEL_ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pergunta\":\"Olá\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        String tokenComOutroSegredo = JWT.create()
                .withIssuer("api-gestao")
                .withSubject("user@gestao.com")
                .withClaim("tenantId", 1L)
                .withExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .sign(Algorithm.HMAC256("outro-segredo-invalido"));

        mockMvc.perform(post("/despesas")
                        .header("Origin", VERCEL_ORIGIN)
                        .header("Authorization", "Bearer " + tokenComOutroSegredo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("Deve liberar preflight OPTIONS do frontend na Vercel com headers CORS")
    void shouldAllowCorsPreflightFromVercelFrontend() throws Exception {
        mockMvc.perform(options("/api/chat")
                        .header("Origin", VERCEL_ORIGIN)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Authorization, Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", VERCEL_ORIGIN));
    }
}
