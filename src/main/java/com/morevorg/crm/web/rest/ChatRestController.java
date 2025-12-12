package com.morevorg.crm.web.rest;

import com.morevorg.crm.service.ChatService;
import com.morevorg.crm.service.dto.ChatMessageDto;
import com.morevorg.crm.service.dto.ChatRoomDto;
import com.morevorg.crm.web.websocket.ChatMessagePayload;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatRestController {

    private final ChatService chatService;

    public ChatRestController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/rooms")
    public List<ChatRoomDto> getRooms() {
        return chatService.getRooms();
    }

    @GetMapping("/rooms/{roomId}")
    public ChatRoomDto getRoom(@PathVariable Long roomId) {
        return chatService.getRoom(roomId);
    }

    @PostMapping("/rooms")
    public ResponseEntity<ChatRoomDto> createRoom(@RequestParam Long taskId,
                                                  @RequestParam String name) {
        ChatRoomDto room = chatService.createRoom(taskId, name);
        return ResponseEntity.ok(room);
    }

    @GetMapping("/rooms/{roomId}/messages")
    public List<ChatMessageDto> getMessages(@PathVariable Long roomId) {
        return chatService.getMessages(roomId);
    }

    @PostMapping("/rooms/{roomId}/messages")
    public ResponseEntity<ChatMessageDto> postMessage(@PathVariable Long roomId,
                                                      @RequestBody ChatMessagePayload payload,
                                                      Principal principal) {
        ChatMessageDto dto = chatService.addMessage(roomId, payload.getContent(), principal.getName());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/rooms/by-task/{taskId}")
    public ChatRoomDto getOrCreateRoomForTask(@PathVariable Long taskId) {
        return chatService.getOrCreateRoomForTask(taskId);
    }
}

