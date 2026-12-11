package com.adeliosys.sample.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.part.ReasoningPart;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * This controller handles chat requests from the index.html chat page.
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatController.class);

    @Autowired
    private ChatClient chatClient;

    /**
     * Process one chat request.
     */
    @PostMapping
    public ChatResponseDto getResponse(@RequestBody ChatRequestDto request) {
        String conversationId = request.conversationId() != null ? request.conversationId() : UUID.randomUUID().toString();

        long timestamp = System.currentTimeMillis();
        try {
            ChatResponse response = chatClient.prompt(request.message())
                    .advisors(SessionAdvisors.session(conversationId))
                    .call().chatResponse();

            Usage usage = response.getMetadata().getUsage();
            AssistantMessage output = response.getResult().getOutput();
            List<String> thoughts = output.getReasoning().stream().map(ReasoningPart::text).toList();

            return new ChatResponseDto(
                    conversationId,
                    output.getText(),
                    usage.getPromptTokens(),
                    usage.getCompletionTokens(),
                    thoughts);
        } finally {
            LOGGER.info("Processed chat request '{}' in {} ms", request.message(), System.currentTimeMillis() - timestamp);
        }
    }
}
