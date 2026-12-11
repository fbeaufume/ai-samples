package com.adeliosys.sample.api;

import com.adeliosys.sample.config.AiConfig;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Basic operations on chat conversations: list conversations, view a conversation, delete a conversation.
 */
@RestController
@RequestMapping("/conversations")
public class ConversationController {

    @Autowired
    private SessionService sessionService;

    /**
     * Return the IDs of the stored conversations.
     */
    @GetMapping()
    public List<String> listConversationIds() {
        return sessionService.findByMetadata(AiConfig.SESSION_KIND, AiConfig.CHAT_SESSION).stream()
                .map(Session::id).toList();
    }

    /**
     * View the content of a given conversation.
     */
    @GetMapping("/{id}")
    public List<Message> viewConversation(@PathVariable String id) {
        return sessionService.getMessages(id).stream()
                .filter(m -> m.getMessageType() == MessageType.USER || m.getMessageType() == MessageType.ASSISTANT)
                .toList();
    }

    /**
     * Clear a given conversation.
     */
    @DeleteMapping("/{id}")
    public void deleteConversation(@PathVariable String id) {
        sessionService.delete(id);
    }
}
