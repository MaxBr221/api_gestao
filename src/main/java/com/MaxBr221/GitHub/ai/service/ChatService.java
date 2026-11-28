package com.MaxBr221.GitHub.ai.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatClient chatClient;

    public String conversar(String pergunta){
        return chatClient.prompt()
                .user(pergunta)
                .call()
                .content();
    }
}
