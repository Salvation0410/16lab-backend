package com.lab16.module.ai.service.impl;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab16.common.exception.BusinessException;
import com.lab16.config.MinimaxProperties;
import com.lab16.module.ai.service.MinimaxService;
import com.lab16.module.ai.vo.AiChatMessage;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Service implementation for minimax operations.
 */
@Service
public class MinimaxServiceImpl implements MinimaxService {

    private final MinimaxProperties minimaxProperties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public MinimaxServiceImpl(MinimaxProperties minimaxProperties, ObjectMapper objectMapper) {
        this.minimaxProperties = minimaxProperties;
        this.objectMapper = objectMapper;
    }

    /**
     * Handles the chat flow.
     */
    @Override
    public String chat(String systemPrompt, String userContent) {
        return chat(systemPrompt, List.of(), userContent);
    }

    /**
     * Handles the chat flow.
     */
    @Override
    public String chat(String systemPrompt, List<AiChatMessage> historyMessages, String userContent) {
        if (!StringUtils.hasText(minimaxProperties.getApiKey())) {
            // 没有配置真实密钥时，保留一个可演示的兜底回复，避免本地启动直接失败。
            return "我会结合你的表达方式来回应：你刚才提到「" + userContent + "」。如果愿意，我们可以先把问题拆成感受、原因和下一步行动。";
        }
        try {
            ChatCompletionsRequest request = new ChatCompletionsRequest();
            request.setModel(minimaxProperties.getModel());
            request.setTemperature(minimaxProperties.getTemperature());
            request.setMaxCompletionTokens(minimaxProperties.getMaxTokens());
            List<AiChatMessage> messages = new ArrayList<>();
            messages.add(new AiChatMessage("system", systemPrompt));
            messages.addAll(historyMessages);
            messages.add(new AiChatMessage("user", userContent));
            request.setMessages(messages);

            String body = objectMapper.writeValueAsString(request);
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(resolveEndpoint()))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + minimaxProperties.getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() / 100 != 2) {
                throw new BusinessException(502, "AI服务调用失败：" + response.statusCode());
            }
            ChatCompletionsResponse result = objectMapper.readValue(response.body(), ChatCompletionsResponse.class);
            String text = result.firstMessageContent();
            if (!StringUtils.hasText(text)) {
                throw new BusinessException(502, "AI服务返回空内容");
            }
            return text;
        } catch (JsonProcessingException exception) {
            throw new BusinessException(500, "AI请求序列化失败");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException(500, "AI请求被中断");
        } catch (Exception exception) {
            throw new BusinessException(502, "AI服务调用异常：" + exception.getMessage());
        }
    }

    /**
     * Handles the resolve endpoint flow.
     */
    private String resolveEndpoint() {
        if (StringUtils.hasText(minimaxProperties.getEndpoint())) {
            return minimaxProperties.getEndpoint();
        }
        return "https://api.minimax.io/v1/chat/completions";
    }

    @Data
    private static class ChatCompletionsRequest {

        private String model;
        private List<AiChatMessage> messages;
        private Double temperature;
        @JsonProperty("max_completion_tokens")
        private Integer maxCompletionTokens;
    }

    @Data
    private static class ChatCompletionsResponse {

        private List<Choice> choices;

        String firstMessageContent() {
            if (choices == null || choices.isEmpty() || choices.get(0).message == null) {
                return null;
            }
            return choices.get(0).message.getContent();
        }
    }

    @Data
    private static class Choice {
        private Message message;
    }

    @Data
    private static class Message {
        private String role;
        private String content;
    }
}
