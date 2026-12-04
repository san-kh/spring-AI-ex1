package com.sankh.ai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class ListOutPutConvertorExConroller {

    private OpenAiChatModel aiChatModel;
    private ChatClient chatClient;


    public ListOutPutConvertorExConroller(OpenAiChatModel aiChatModel) {
        this.chatClient= ChatClient.create(aiChatModel);
    }

    @GetMapping("movies")
    public List<String> getMovies(@RequestParam String name){
        String message= """
                List Top 5 movies of {name}
                {format}
                """;
        ListOutputConverter opc=new ListOutputConverter(new DefaultConversionService());

  // PromptTemplate template=new PromptTemplate(message , Map.of("name",name, "format",opc.getFormat() ));


        PromptTemplate promptTemplate=new PromptTemplate(message);
        Prompt prompt=promptTemplate.create( Map.of("name",name, "format",opc.getFormat() ));

   //Prompt prompt=template.create();
   List<String> movies=opc.convert(chatClient.prompt(prompt).call().content());
   return movies;

    }
}
