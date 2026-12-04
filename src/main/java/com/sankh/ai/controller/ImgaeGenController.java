package com.sankh.ai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@RestController
public class ImgaeGenController {

    private ChatClient chatClient;
    private OpenAiImageModel openAiImageModel;

    public ImgaeGenController(OpenAiImageModel openAiImageModel, OpenAiChatModel openAiChatModel) {
        this.openAiImageModel=openAiImageModel;
        this.chatClient= ChatClient.create(openAiChatModel);
    }

///*    @GetMapping("/image/{query}")
//    public String genImage(@PathVariable String query){
//        ImagePrompt imagePrompt=new ImagePrompt(query);
//      ImageResponse imageResponse= openAiImageModel.call(imagePrompt);
//      return imageResponse.getResult().getOutput().getUrl();
//    }*/

@GetMapping("/image/{query}")
    public String genImage(@PathVariable("query") String query) throws IOException {

        ImagePrompt imagePrompt = new ImagePrompt(query, OpenAiImageOptions.builder()
                .quality("high")
                .height(1024)
                .width(1024)
               // .style("real")
                .build());

        ImageResponse imageResponse = openAiImageModel.call(imagePrompt);

        String base64Image= imageResponse.getResult().getOutput().getB64Json();

    if (base64Image == null || base64Image.isBlank()) {
        return "No Base64 image data received.";
    }

    byte[] imageBytes = Base64.getDecoder().decode(base64Image);
    Path imagePath = Path.of("generated-image.png");
    Files.write(imagePath, imageBytes);
    return "Image saved successfully at: " + imagePath.toAbsolutePath();


    }

    @PostMapping("image/describe")
    public String descImage(@RequestParam String query, @RequestParam MultipartFile file){

    //use user to pass image file
        //we r useing user of consumer object with help of lambda exp

    return chatClient.prompt()
            .user(us->us.text(query).media(MimeTypeUtils.IMAGE_PNG,file.getResource()))
            .call()
            .content();

    }


}
