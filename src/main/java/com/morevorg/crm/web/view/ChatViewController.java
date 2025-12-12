package com.morevorg.crm.web.view;

import com.morevorg.crm.service.ChatService;
import com.morevorg.crm.service.dto.ChatRoomDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ChatViewController {

    private final ChatService chatService;

    public ChatViewController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam("taskId") Long taskId, Model model) {
        ChatRoomDto room = chatService.getOrCreateRoomForTask(taskId);
        model.addAttribute("roomId", room.getId());
        model.addAttribute("taskId", taskId);
        model.addAttribute("roomName", room.getName());
        return "chat";
    }
}

