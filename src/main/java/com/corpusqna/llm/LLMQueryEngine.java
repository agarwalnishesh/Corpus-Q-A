package com.corpusqna.llm;

import com.corpusqna.model.Paragraph;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Engine for querying Large Language Models with corpus context
 */
public class LLMQueryEngine {
    private String apiKey;
    private String apiEndpoint;
    private ObjectMapper objectMapper;
    private CloseableHttpClient httpClient;

    public LLMQueryEngine(String apiKey) {
        this.apiKey = apiKey;
        this.apiEndpoint = "https://api.openai.com/v1/chat/completions";
        this.objectMapper = new ObjectMapper();
        this.httpClient = HttpClients.createDefault();
    }

    /**
     * Query the LLM with context from top-k paragraphs
     */
    public String queryLLM(String query, List<Paragraph> contextParagraphs) {
        try {
            // Build context from paragraphs
            String context = buildContext(contextParagraphs);
            
            // Build prompt
            String prompt = buildPrompt(query, context);
            
            // Make API call
            String response = makeAPICall(prompt);
            
            return response;
        } catch (Exception e) {
            return "Error querying LLM: " + e.getMessage();
        }
    }

    private String buildContext(List<Paragraph> paragraphs) {
        StringBuilder context = new StringBuilder();
        context.append("Based on the following context from the corpus:\n\n");
        
        for (int i = 0; i < paragraphs.size(); i++) {
            Paragraph p = paragraphs.get(i);
            context.append(String.format("[Paragraph %d from '%s']\n", 
                                      i + 1, p.getBookTitle()));
            context.append(p.getContent()).append("\n\n");
        }
        
        return context.toString();
    }

    private String buildPrompt(String query, String context) {
        return String.format(
            "Context:\n%s\n\nQuestion: %s\n\n" +
            "Please provide a comprehensive answer based on the context provided above. " +
            "If the context doesn't contain enough information to answer the question, " +
            "please state that clearly. Cite specific paragraphs when possible.",
            context, query
        );
    }

    private String makeAPICall(String prompt) throws Exception {
        // Create request body
        Map<String, Object> requestBody = Map.of(
            "model", "gpt-3.5-turbo",
            "messages", List.of(
                Map.of("role", "user", "content", prompt)
            ),
            "max_tokens", 1000,
            "temperature", 0.7
        );

        String jsonBody = objectMapper.writeValueAsString(requestBody);
        
        // Create HTTP request
        HttpPost httpPost = new HttpPost(apiEndpoint);
        httpPost.setHeader("Authorization", "Bearer " + apiKey);
        httpPost.setHeader("Content-Type", "application/json");
        httpPost.setEntity(new StringEntity(jsonBody));

        // Execute request
        try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
            HttpEntity entity = response.getEntity();
            String responseBody = EntityUtils.toString(entity);
            
            // Parse response
            Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");
            
            if (choices != null && !choices.isEmpty()) {
                Map<String, Object> firstChoice = choices.get(0);
                Map<String, Object> message = (Map<String, Object>) firstChoice.get("message");
                return (String) message.get("content");
            } else {
                return "No response from LLM";
            }
        }
    }

    /**
     * Alternative method using the provided query_llm function
     */
    public String queryLLMWithFunction(String query, List<Paragraph> contextParagraphs) {
        // This would call the provided query_llm function
        // For now, we'll use our own implementation
        return queryLLM(query, contextParagraphs);
    }

    /**
     * Close HTTP client
     */
    public void close() {
        try {
            httpClient.close();
        } catch (Exception e) {
            // Ignore
        }
    }
}
