package com.sankh.ai.controller;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.ai.openai.audio.speech.SpeechPrompt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class AudioGenController {
    private OpenAiAudioTranscriptionModel openAiAudioTranscriptionModel;
    private OpenAiAudioSpeechModel audioSpeechModel;

    public AudioGenController(OpenAiAudioTranscriptionModel openAiAudioTranscriptionModel,OpenAiAudioSpeechModel audioSpeechModel) {
        this.openAiAudioTranscriptionModel = openAiAudioTranscriptionModel;
        this.audioSpeechModel=audioSpeechModel;
    }

    @PostMapping("/api/stt")
    public String speechToText(@RequestParam MultipartFile file){

        OpenAiAudioTranscriptionOptions options =
                OpenAiAudioTranscriptionOptions.builder()
                        .responseFormat(OpenAiAudioApi.TranscriptResponseFormat.SRT)
                        .build();

        AudioTranscriptionPrompt audioTranscriptionPrompt=new AudioTranscriptionPrompt(file.getResource(),options);

        return openAiAudioTranscriptionModel.call(audioTranscriptionPrompt).getResult().getOutput();
    }
    @PostMapping("/api/tts")
    public byte[] TextToSpeech(@RequestParam String text){
        OpenAiAudioSpeechOptions speechOptions=OpenAiAudioSpeechOptions
                .builder()
                .speed(1.2f)
                .voice(OpenAiAudioApi.SpeechRequest.Voice.SAGE)
                .build();

        SpeechPrompt prompt=new SpeechPrompt(text,speechOptions);
        return audioSpeechModel.call(prompt).getResult().getOutput();
    }
}
