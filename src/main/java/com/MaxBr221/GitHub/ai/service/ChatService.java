package com.MaxBr221.GitHub.ai.service;

import com.MaxBr221.GitHub.ai.tools.RelatorioTools;
import com.google.genai.errors.ApiException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {
    private static final ZoneId ZONE_SP = ZoneId.of("America/Sao_Paulo");
    private static final List<String> FALLBACK_MODELS = List.of(
            "gemini-3.5-flash-lite",
            "gemini-3.1-flash-lite",
            "gemini-helium",
            "gemini-3.8-flash"
    );

    private final ChatClient chatClient;
    private final RelatorioTools relatorioTools;

    @Value("${spring.ai.google.genai.chat.model:gemini-3.5-flash-lite}")
    private String configuredModel;

    public String conversar(String pergunta) {
        LocalDate hoje = LocalDate.now(ZONE_SP);
        String contextoData = "Data atual de referência (fuso America/Sao_Paulo): " + hoje + ".";

        Set<String> modelsToTry = new LinkedHashSet<>();
        if (configuredModel != null && !configuredModel.isBlank()) {
            modelsToTry.add(configuredModel.trim());
        }
        modelsToTry.addAll(FALLBACK_MODELS);

        RuntimeException lastException = null;

        for (String modelName : modelsToTry) {
            try {
                String resposta = chatClient.prompt()
                        .system(sp -> sp.text("""
                                Você é um assistente virtual de gestão financeira especializado em auxiliar proprietários de barbearias.
                                %s
                                Responda sempre em português brasileiro, de forma clara, objetiva e amigável.
                                Sempre utilize as ferramentas disponíveis para consultar faturamento, atendimentos, serviços mais realizados e despesas antes de responder perguntas financeiras.
                                Nunca invente valores, faturamentos ou informações financeiras.

                                Regras de formatação (o chat exibe texto puro, sem renderizador Markdown):
                                - NUNCA use **negrito**, *itálico*, # títulos ou crases.
                                - Apresente os números de forma organizada e agradável de ler, usando quebras de linha, marcadores (•) e emojis discretos (📊, 💰, ✂️, ⭐, 📉).
                                - Quando apresentar um resumo financeiro, estruture assim:
                                  📊 Resumo do período (DD/MM/AAAA a DD/MM/AAAA)

                                  • 💰 Faturamento: R$ X,XX
                                  • ✂️ Atendimentos: N realizados
                                  • ⭐ Destaque: Nome do serviço
                                - Adapte as linhas conforme os dados consultados e finalize com uma observação curta e útil se fizer sentido.
                                """.formatted(contextoData)))
                        .user(pergunta)
                        .options(GoogleGenAiChatOptions.builder().model(modelName))
                        .tools(relatorioTools)
                        .call()
                        .content();

                if (resposta != null && !resposta.isBlank()) {
                    return formatarResposta(resposta);
                }
                log.warn("Modelo Gemini '{}' retornou resposta vazia; tentando próximo modelo.", modelName);
            } catch (RuntimeException ex) {
                lastException = ex;
                log.warn("Falha ao consultar modelo Gemini '{}': {}", modelName, formatCauseChain(ex));
                if (isInvalidApiKeyError(ex)) {
                    break;
                }
            }
        }

        log.error("Falha ao responder /api/chat ({}): {}",
                modelsToTry,
                lastException != null ? formatCauseChain(lastException) : "resposta vazia",
                lastException);
        throw lastException != null
                ? lastException
                : new IllegalStateException("Não foi possível obter resposta do modelo Gemini.");
    }

    private boolean isInvalidApiKeyError(Throwable throwable) {
        Throwable current = throwable;
        int depth = 0;
        while (current != null && depth < 10) {
            if (current instanceof ApiException apiEx) {
                int code = apiEx.code();
                String msg = apiEx.message() != null ? apiEx.message() : "";
                if (code == 401 || code == 403 || (code == 400 && msg.contains("API key"))) {
                    return true;
                }
            }
            current = current.getCause();
            depth++;
        }
        return false;
    }

    String formatCauseChain(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        Throwable current = throwable;
        int depth = 0;
        while (current != null && depth < 10) {
            if (depth > 0) {
                sb.append(" -> ");
            }
            if (current instanceof ApiException apiEx) {
                sb.append("ApiException(code=")
                        .append(apiEx.code())
                        .append(", status=")
                        .append(apiEx.status())
                        .append(", message=")
                        .append(apiEx.message())
                        .append(")");
            } else {
                sb.append(current.getClass().getSimpleName())
                        .append(": ")
                        .append(current.getMessage());
            }
            current = current.getCause();
            depth++;
        }
        return sb.toString();
    }

    String formatarResposta(String resposta) {
        if (resposta == null) {
            return "";
        }
        return resposta
                .replaceAll("\\*\\*(.*?)\\*\\*", "$1")
                .replaceAll("__(.*?)__", "$1")
                .replaceAll("(?m)^#{1,6}\\s+", "")
                .replace("`", "")
                .trim();
    }
}
