package com.adeliosys.sample.api;

import java.util.List;

public record ChatResponseDto(
        String conversationId,
        String message,
        Integer promptTokens,
        Integer completionTokens,
        List<String> thoughts) {
}
