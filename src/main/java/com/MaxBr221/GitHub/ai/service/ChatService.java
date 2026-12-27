package com.MaxBr221.GitHub.ai.service;

import com.MaxBr221.GitHub.ai.tools.RelatorioTools;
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
                                Responda sempre em português brasileiro, de forma clara, objetiva e educada.
                                Sempre utilize as ferramentas disponíveis para consultar faturamento, atendimentos, serviços mais realizados e despesas antes de responder perguntas financeiras.
                                Nunca invente valores, faturamentos ou informações financeiras.
                                """.formatted(contextoData)))
                        .user(pergunta)
                        .options(GoogleGenAiChatOptions.builder().model(modelName).build())
                        .tools(relatorioTools)
                        .call()
                        .content();

                if (resposta != null && !resposta.isBlank()) {
                    return resposta;
                }
                log.warn("Modelo Gemini '{}' retornou resposta vazia; tentando próximo modelo.", modelName);
            } catch (RuntimeException ex) {
                lastException = ex;
                log.warn("Falha ao consultar modelo Gemini '{}': {}", modelName, ex.getMessage());
            }
        }

        log.error("Todos os modelos Gemini falharam ao responder /api/chat", lastException);
        throw lastException != null
                ? lastException
                : new IllegalStateException("Não foi possível obter resposta do modelo Gemini.");
    }
}
