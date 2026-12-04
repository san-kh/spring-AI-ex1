package com.sankh.ai.controller;

import org.springframework.ai.chat.client.ChatClient;


import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;

import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class OpenAIController {
    //provided by Spring as layer to communicate with LLM
    private OpenAiChatModel openAiChatModel;
    private ChatClient chatClient;

    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private VectorStore vectorStore;

    @PostMapping("/api/product")
    public List<Document> getProducts(@RequestParam String text){
       //return vectorStoree.similaritySearch(text);
        return vectorStore.similaritySearch(SearchRequest.builder().query(text).topK(3).build());

    }

//Example OF RAG

    @PostMapping("/api/usingRAG/ask")
    public String getAnswerUsingRAG(@RequestParam String query){
        return chatClient.
                prompt(query).
                advisors(new QuestionAnswerAdvisor(vectorStore)).
                call().
                content();

    }

    @PostMapping("/api/embedding")
    public float[] embedding(@RequestParam String text){
   return embeddingModel.embed(text);

    }

    @PostMapping("/api/similarity")
    public double similarity(@RequestParam String text1,@RequestParam String text2){
        float[] embedding1=embeddingModel.embed(text1);
        float[] embedding2=embeddingModel.embed(text2);

        double dotProduct = 0;
        double norm1 = 0;
        double norm2 = 0;

        for (int i = 0; i < embedding1.length; i++) {
            dotProduct += embedding1[i] * embedding2[i];
            norm1 += Math.pow(embedding1[i], 2);
            norm2 += Math.pow(embedding2[i], 2);
        }

        return dotProduct*100 / (Math.sqrt(norm1) * Math.sqrt(norm2));

    }




    @GetMapping("/api/{pathvariable}")
    public String getMessage(@PathVariable String pathvariable)
    {
        return " Hello World " + pathvariable;
    }

    ChatMemory chatMemory = MessageWindowChatMemory.builder().build();

    public OpenAIController(ChatClient.Builder builder, OpenAiChatModel openAiChatModel) {
        this.openAiChatModel = openAiChatModel;
        this.chatClient = builder
                          .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory)
                                  .build())
                          .build();
    }



    @GetMapping("/api/chatmodel/{message}")
    public String getOpenAIChatModelResponse(@PathVariable String message){
        System.out.println("=========================");
        String openAIResponse=openAiChatModel.call(message);
       return openAIResponse;
    }

    @GetMapping("/api/chatclient/{message}")
    public ResponseEntity<String> getOpenAIChatClientResponse(@PathVariable String message){

        String openAIResponse=chatClient
                .prompt(message)
                .call()
                .content();
        return ResponseEntity.ok(openAIResponse);
    }

    @PostMapping("/api/recommend")
    public ResponseEntity<String> recommend(@RequestParam String type,@RequestParam String year,@RequestParam String lang){

        String tempt= """
                I want to watch a{type} movie tonight with good rating,
                looking for movies arround this year {year}.
                The language i am looking for {lang}.
                suggests one specific movie and tell me the length and cast of the movie.
                
                response format should be like:
                1. Movie Name:
                2. Basic Plot:
                3. cast:
                4. length:
                5. IMDB rating:
                
                """;


        PromptTemplate promptTemplate=new PromptTemplate(tempt);
        Prompt prompt=promptTemplate.create(Map.of("type",type,"year",year,"lang",lang));

        String response = chatClient
                .prompt(prompt)
                .call()
                .content();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }






}
