package com.sankh.ai.vectorstore;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer {

    @Autowired
    VectorStore vectorStore;

    @PostConstruct
    public void initData(){
        //read data from file and converts it into chunks with Spring Ai
        TextReader textReader=new TextReader(new ClassPathResource("product_details.txt"));

        //convert this docs into chunks
        TokenTextSplitter textSplitter=new TokenTextSplitter(100, 30, 5, 500, false);
        //get data from txt file and split into chunks of documents
          List<Document> documents= textSplitter.split(textReader.get());

        vectorStore.add(documents);
    }
}
