package com.automate.vdo.demovdo.serviceimpl;

import org.springframework.stereotype.Service;
import com.automate.vdo.demovdo.service.ScriptService;
import okhttp3.*;

@Service
public class ScriptServiceImpl implements ScriptService {

    private static final String API_KEY = "xxxxxxxxxxxx";

    @Override
    public String generateConversation(String topic) throws Exception {

        OkHttpClient client = new OkHttpClient();

        String requestBody = """
        		{
        		  "model": "llama-3.1-8b-instant",
        		  "messages": [
        		    {
        		      "role": "user",
        		      "content": "Create a short boy and girl conversation about %s. Format like:\\nBoy: ...\\nGirl: ..."
        		    }
        		  ]
        		}
        		""".formatted(topic);

        Request request = new Request.Builder()
                .url("https://api.groq.com/openai/v1/chat/completions")
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(
                        requestBody,
                        MediaType.parse("application/json")
                ))
                .build();

        Response response = client.newCall(request).execute();

        if (!response.isSuccessful()) {
            throw new RuntimeException("API Error: " + response.body().string());
        }

        return response.body().string();
    }
}