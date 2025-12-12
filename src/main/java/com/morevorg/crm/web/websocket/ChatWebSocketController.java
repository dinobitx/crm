package com.morevorg.crm.web.websocket;

import com.morevorg.crm.service.ChatService;
import com.morevorg.crm.service.dto.ChatMessageDto;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatWebSocketController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatWebSocketController(ChatService chatService,
                                   SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat/{roomId}")
    public void sendMessage(@DestinationVariable Long roomId,
                            ChatMessagePayload payload,
                            Principal principal) {
        String username = principal.getName();
        ChatMessageDto saved = chatService.addMessage(roomId, payload.getContent(), username);
        messagingTemplate.convertAndSend("/topic/chat/" + roomId, saved);
    }
}

