package com.MaxBr221.GitHub.ai.service;

import com.MaxBr221.GitHub.ai.tools.RelatorioTools;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatClient chatClient;
    private final RelatorioTools relatorioTools;


    public String conversar(String pergunta){
        return chatClient.prompt()
                .user(pergunta)
                .tools(relatorioTools)
                .call()
                .content();
    }
}
