package com.MaxBr221.GitHub.controller;

import com.MaxBr221.GitHub.ai.service.ChatService;
import com.MaxBr221.GitHub.dtos.entitysDTO.ChatRequestDTO;
import com.MaxBr221.GitHub.dtos.entitysDTO.ChatResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RequestMapping("/api/chat")
@RestController
@Slf4j
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatResponseDTO> conversar(@RequestBody ChatRequestDTO requestDTO){
        String resposta = chatService.conversar(requestDTO.pergunta());
        log.info("MCP respondendo ao usuário..");
        return ResponseEntity.ok((new ChatResponseDTO(resposta)));
    }
}
