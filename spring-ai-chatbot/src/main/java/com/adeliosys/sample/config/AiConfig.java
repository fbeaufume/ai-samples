package com.adeliosys.sample.config;

import com.adeliosys.sample.service.WeatherService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class AiConfig {

    private static final String SYSTEM_PROMPT = "You are a polite, friendly and helpful assistant.";

    public static final String SESSION_KIND = "kind";
    public static final String CHAT_SESSION = "chat";

    @Bean
    public SessionService sessionService() {
        return DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder().build()).build();
    }

    @Bean
    ChatClient chatClient(ChatClient.Builder builder, SessionService sessionService, WeatherService weatherService) {
        return builder
                // Define the chat personality and behavior
                .defaultSystem(SYSTEM_PROMPT)
                // Conversations support
                .defaultAdvisors(a -> a.param(SessionMemoryAdvisor.SESSION_METADATA_CONTEXT_KEY,
                        Map.of(SESSION_KIND, CHAT_SESSION)))
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .memory(memory -> memory.eventFilter(EventFilter.lastN(20)))
                        .build())
                // Log LLM requests and responses (the corresponding logger must be enabled in the logging configuration)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                // Declare the tools used by the function calling
                .defaultTools(weatherService)
                .build();
    }
}
