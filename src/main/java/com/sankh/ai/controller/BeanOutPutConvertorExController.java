package com.sankh.ai.controller;

import com.sankh.ai.pojo.Movie;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class BeanOutPutConvertorExController {


        private OpenAiChatModel aiChatModel;
        private ChatClient chatClient;


    public BeanOutPutConvertorExController(OpenAiChatModel aiChatModel) {
        this.chatClient= ChatClient.create(aiChatModel);
    }

        @GetMapping("/moviedetails")
        public Movie getMovieDetails(@RequestParam String name) {
            String message = """
                    Get me best movies of {name}
                    {format}
                    """;
            BeanOutputConverter<Movie> beanOutputConverter=new BeanOutputConverter<Movie>(Movie.class);

            PromptTemplate promptTemplate = new PromptTemplate(message);
            Prompt prompt = promptTemplate.create(Map.of("name", name, "format", beanOutputConverter.getFormat()));

            //Prompt prompt=template.create();
            Movie movie = beanOutputConverter.convert(chatClient.prompt(prompt).call().content());
            return movie;

        }

    @GetMapping("/movieList")
    public List<Movie> getMovieList(@RequestParam String name) {
        String message = """
                    Get me best movies of {name}
                    {format}
                    """;
        BeanOutputConverter<List<Movie>> beanOutputConverter=
                new BeanOutputConverter<>(new ParameterizedTypeReference<List<Movie>> () {} );

        PromptTemplate promptTemplate = new PromptTemplate(message);
        Prompt prompt = promptTemplate.create(Map.of("name", name, "format", beanOutputConverter.getFormat()));

        //Prompt prompt=template.create();
        List<Movie> movies = beanOutputConverter.convert(chatClient.prompt(prompt).call().content());
        System.out.println("****************"+movies.toString());
        return movies;


    }
}
