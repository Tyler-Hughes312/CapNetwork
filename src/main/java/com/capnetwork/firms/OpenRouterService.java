package com.capnetwork.firms;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;
import org.json.JSONArray;

public class OpenRouterService {
    private static final String API_ENDPOINT = "https://openrouter.ai/api/v1/chat/completions";
    private String apiKey;
    private ResponseCallback responseCallback;

    public interface ResponseCallback {
        void onPartialResponse(String text);
        void onComplete();
        void onError(String error);
    }

    public OpenRouterService() {
        loadApiKey();
    }

    public void setResponseCallback(ResponseCallback callback) {
        this.responseCallback = callback;
    }
    
    private void loadApiKey() {
        try {
            System.out.println("Attempting to load OpenRouter API key...");
            String filePath = System.getProperty("user.dir") + "/OpenRouterAPI.txt";
            System.out.println("Reading from file: " + filePath);
            BufferedReader reader = new BufferedReader(new FileReader(filePath));
            String apiKeyLine = reader.readLine();
            System.out.println("Read line from file: " + apiKeyLine);
            reader.close();

            if (apiKeyLine != null && apiKeyLine.contains("=")) {
                this.apiKey = apiKeyLine.split("=")[1].trim().replaceAll("\\s+", "");
                System.out.println("Extracted API key: " + this.apiKey);
            }

            if (this.apiKey == null || this.apiKey.isEmpty() || this.apiKey.equals("your_openrouter_api_key_here")) {
                throw new IOException("Invalid API key format or using placeholder key");
            }

            if (!this.apiKey.startsWith("sk-or-v1-")) {
                throw new IOException("Invalid OpenRouter API key format - must start with 'sk-or-v1-'");
            }
        } catch (IOException e) {
            System.err.println("Error loading OpenRouter API key: " + e.getMessage());
            throw new RuntimeException("Failed to load API key", e);
        }
    }
    
    public String askQuestion(String question) throws IOException {
        URL url = new URL(API_ENDPOINT);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setRequestProperty("HTTP-Referer", "https://github.com/tylerhughes/CapNetwork");
        conn.setRequestProperty("X-Title", "CapNetwork");
        conn.setDoOutput(true);
        
        // Set shorter timeout values for faster responses
        conn.setConnectTimeout(5000);  // 5 seconds
        conn.setReadTimeout(30000);    // 30 seconds

        // Prepare the request body with optimized parameters
        JSONObject requestBody = new JSONObject();
        requestBody.put("model", "deepseek/deepseek-r1-distill-llama-8b");
        requestBody.put("stream", true); // Enable streaming
        
        // Create messages array with the user's question
        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.put("role", "user");
        message.put("content", question);
        messages.put(message);
        requestBody.put("messages", messages);
        
        // Add parameters optimized for faster responses
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 2000);    // Reasonable default, can still handle longer responses
        requestBody.put("top_p", 0.9);
        requestBody.put("frequency_penalty", 0.0);
        requestBody.put("presence_penalty", 0.0);

        String requestBodyStr = requestBody.toString();

        // Send the request
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = requestBodyStr.getBytes("utf-8");
            os.write(input, 0, input.length);
            os.flush();
        }

        // Check for error response
        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            StringBuilder errorResponse = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), "utf-8"))) {
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    errorResponse.append(responseLine);
                }
            }
            String errorMessage = "OpenRouter API request failed with code " + responseCode;
            if (responseCode == 401) {
                errorMessage += ": Authentication failed. Please check your API key.";
            } else if (responseCode == 402) {
                errorMessage += ": Insufficient credits. Please add credits to your OpenRouter account.";
            } else if (responseCode == 429) {
                errorMessage += ": Rate limit exceeded. Please wait before making more requests.";
            }
            errorMessage += " Response: " + errorResponse.toString();
            if (responseCallback != null) {
                responseCallback.onError(errorMessage);
            }
            throw new IOException(errorMessage);
        }

        // Process streaming response
        StringBuilder fullResponse = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("data: ")) {
                    String jsonStr = line.substring(6).trim();
                    if (jsonStr.equals("[DONE]")) {
                        break;
                    }
                    try {
                        JSONObject streamResponse = new JSONObject(jsonStr);
                        if (streamResponse.has("choices")) {
                            JSONObject choice = streamResponse.getJSONArray("choices").getJSONObject(0);
                            if (choice.has("delta")) {
                                JSONObject delta = choice.getJSONObject("delta");
                                if (delta.has("content")) {
                                    String content = delta.getString("content");
                                    fullResponse.append(content);
                                    if (responseCallback != null) {
                                        responseCallback.onPartialResponse(content);
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Error parsing streaming response: " + e.getMessage());
                    }
                }
            }
        }

        if (responseCallback != null) {
            responseCallback.onComplete();
        }
        return fullResponse.toString();
    }
    
    public void testConnection() throws IOException {
        String testQuestion = "Hello, this is a test message. Please respond with a short greeting to confirm the connection is working.";
        try {
            String response = askQuestion(testQuestion);
            System.out.println("Connection successful!");
            System.out.println("Response from DeepSeek: " + response);
        } catch (IOException e) {
            System.err.println("Connection failed!");
            System.err.println("Error: " + e.getMessage());
            throw e;
        }
    }
} 