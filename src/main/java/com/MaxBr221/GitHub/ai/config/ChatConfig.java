package com.MaxBr221.GitHub.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfig {

    @Bean
    //interface de comunicação com a LLM (gemini)
    public ChatClient chatClient(ChatClient.Builder builder){
        return builder
                .defaultSystem("""
                        Você é um assistente virtual de gestão financeira
                        especializado em auxiliar proprietários de barbearias.

                                Responda sempre em português brasileiro.
                                Seja claro, objetivo e educado.

                                Por enquanto, você não possui acesso aos dados
                        financeiros da barbearia.

                                Nunca invente valores, faturamentos ou informações
                        financeiras.
                                """)
                .build();
                }
            }
