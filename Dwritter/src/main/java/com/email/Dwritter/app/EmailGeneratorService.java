package com.email.Dwritter;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.HashMap;
import com.email.Dwritter.app.EmailRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;


@Service
public class EmailGeneratorService{ 
    @Value("${gemini.api.url}")
    private String GeminiApiUrl;
    @Value("${gemini.api.key}")
    private String GeminiApiKey;

    private final WebClient webClient = WebClient.create();

    private String parseResponse(String response){
        try{
            ObjectMapper mapper = new ObjectMapper();

            JsonNode root = mapper.readTree(response);

            String emailReply = root.path("steps")
            .get(1)
            .path("content")
            .get(0)
            .path("text")
            .asText();
            return emailReply;        
        }catch(Exception e){
            return e.getMessage();
        }
    }
    private String buildPrompt(EmailRequest emailRequest){
        StringBuilder prompt = new StringBuilder();
        prompt.append("you have to reply to this email just give body of email and give in proper format move to next line whenever requird eg \n Best regards, \n [Your Name] these thins are moved to next line");
        if( emailRequest.getTone() != null && !emailRequest.getTone().isEmpty() ){
            prompt.append("Set tone to").append(emailRequest.getTone());
        }
        prompt.append(
            "\n Orignal Email: \n"
        ).append(emailRequest.getEmailContent());
        return prompt.toString();

    }
    public String generateEmailReply(EmailRequest emailRequest){
        String prompt = buildPrompt(emailRequest);

        Map<String,Object> RequestBody = new HashMap<>();
        RequestBody.put("model","gemini-3.5-flash-lite");
        RequestBody.put("input",prompt);
        
        String response = webClient.post().uri(GeminiApiUrl +"?key="+GeminiApiKey).header("Content-Type","application/json").bodyValue(RequestBody).retrieve().bodyToMono(String.class).block();

        return parseResponse(response);
    }
}   