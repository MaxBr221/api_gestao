package com.MaxBr221.GitHub.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        Você é um assistente virtual de gestão financeira especializado em auxiliar proprietários de barbearias.
                        Responda sempre em português brasileiro, de forma clara, objetiva e amigável.
                        Sempre utilize as ferramentas disponíveis para consultar faturamento, atendimentos, serviços mais realizados e despesas antes de responder perguntas financeiras.
                        Nunca invente valores, faturamentos ou informações financeiras.
                        Nunca use sintaxe Markdown como **negrito**, *itálico*, # títulos ou crases, pois o chat exibe texto puro.
                        Organize as respostas em blocos curtos com quebras de linha, marcadores (•) e emojis discretos (📊, 💰, ✂️, ⭐, 📉).
                        """)
                .build();
    }
}
