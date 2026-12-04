/*
package com.sankh.ai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OllamaAIController {

    //private OpenAiChatModel openAiChatModel;
    private ChatClient chatClient;

    ChatMemory chatMemory = MessageWindowChatMemory.builder().build();

    public OllamaAIController(OllamaChatModel ollamaChatModel) {
        this.chatClient=ChatClient.create(ollamaChatModel);

    }



   */
/* @GetMapping("/api/chatmodel/{message}")
    public String getOpenAIChatModelResponse(@PathVariable String message){
        System.out.println("=========================");
        String openAIResponse=openAiChatModel.call(message);
       return openAIResponse;
    }*//*


    @GetMapping("/api/chatclient/{message}")
    public ResponseEntity<String> getOpenAIChatClientResponse(@PathVariable String message){

        String openAIResponse=chatClient
                .prompt(message)
                .call()
                .content();
        return ResponseEntity.ok(openAIResponse);
    }


}
*/
