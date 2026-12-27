package com.MaxBr221.GitHub.ai.service;

import com.MaxBr221.GitHub.ai.tools.RelatorioTools;
import com.google.genai.errors.ApiException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatClient chatClient;

    @Mock
    private RelatorioTools relatorioTools;

    @Test
    @DisplayName("Deve formatar cadeia de causas expondo código, status e mensagem da ApiException")
    void shouldFormatApiExceptionCauseChain() {
        ChatService service = new ChatService(chatClient, relatorioTools);
        ApiException apiEx = new ApiException(403, "PERMISSION_DENIED", "Your API key was reported as leaked.");
        RuntimeException wrapper = new RuntimeException("Failed to generate content", apiEx);

        String formatted = service.formatCauseChain(wrapper);

        assertThat(formatted)
                .contains("RuntimeException: Failed to generate content")
                .contains("ApiException(code=403, status=PERMISSION_DENIED, message=Your API key was reported as leaked.)");
    }

    @Test
    @DisplayName("Deve remover marcações Markdown cruas preservando estrutura e valores")
    void shouldStripRawMarkdownFromAssistantResponse() {
        ChatService service = new ChatService(chatClient, relatorioTools);
        String raw = """
                ### 📊 Resumo
                • 💰 Faturamento: **R$ 35,00**
                • ✂️ Atendimentos: __1__
                • ⭐ Destaque: `Corte Navalhado`
                """;

        String formatted = service.formatarResposta(raw);

        assertThat(formatted)
                .doesNotContain("**")
                .doesNotContain("__")
                .doesNotContain("###")
                .doesNotContain("`")
                .contains("• 💰 Faturamento: R$ 35,00")
                .contains("• ⭐ Destaque: Corte Navalhado");
    }
}
