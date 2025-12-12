package com.morevorg.crm.service;

import com.morevorg.crm.domain.ChatMessage;
import com.morevorg.crm.domain.ChatRoom;
import com.morevorg.crm.domain.SubscriptionType;
import com.morevorg.crm.domain.Task;
import com.morevorg.crm.domain.User;
import com.morevorg.crm.repository.ChatMessageRepository;
import com.morevorg.crm.repository.ChatRoomRepository;
import com.morevorg.crm.repository.TaskRepository;
import com.morevorg.crm.repository.UserRepository;
import com.morevorg.crm.service.dto.ChatMessageDto;
import com.morevorg.crm.service.dto.ChatRoomDto;
import com.morevorg.crm.service.mapper.ChatMessageMapper;
import com.morevorg.crm.service.mapper.ChatRoomMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final ChatRoomMapper chatRoomMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final SubscriptionService subscriptionService;

    public ChatService(ChatRoomRepository chatRoomRepository,
                       ChatMessageRepository chatMessageRepository,
                       TaskRepository taskRepository,
                       UserRepository userRepository,
                       AuditService auditService,
                       ChatRoomMapper chatRoomMapper,
                       ChatMessageMapper chatMessageMapper,
                       SubscriptionService subscriptionService) {
        this.chatRoomRepository = chatRoomRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.chatRoomMapper = chatRoomMapper;
        this.chatMessageMapper = chatMessageMapper;
        this.subscriptionService = subscriptionService;
    }

    public ChatRoomDto createRoom(Long taskId, String name) {
        Task task = taskRepository.findById(taskId).orElseThrow();
        ChatRoom room = new ChatRoom();
        room.setName(name);
        room.setTask(task);
        ChatRoom saved = chatRoomRepository.save(room);
        auditService.audit("CHAT_ROOM_CREATE", "roomId=" + saved.getId() + " taskId=" + taskId);
        return chatRoomMapper.toDto(saved);
    }

    @Transactional
    public ChatRoomDto getOrCreateRoomForTask(Long taskId) {
        ChatRoom room = chatRoomRepository.findAll().stream()
                .filter(r -> r.getTask() != null && r.getTask().getId().equals(taskId))
                .findFirst()
                .orElseGet(() -> {
                    Task task = taskRepository.findById(taskId).orElseThrow();
                    ChatRoom newRoom = new ChatRoom();
                    newRoom.setName("Task #" + taskId);
                    newRoom.setTask(task);
                    ChatRoom saved = chatRoomRepository.save(newRoom);
                    auditService.audit("CHAT_ROOM_CREATE", "roomId=" + saved.getId() + " taskId=" + taskId);
                    return saved;
                });
        return chatRoomMapper.toDto(room);
    }

    @Transactional(readOnly = true)
    public List<ChatRoomDto> getRooms() {
        return chatRoomRepository.findAll().stream()
                .map(chatRoomMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChatRoomDto getRoom(Long roomId) {
        ChatRoom room = chatRoomRepository.findById(roomId).orElseThrow();
        return chatRoomMapper.toDto(room);
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDto> getMessages(Long roomId) {
        return chatMessageRepository.findByRoomIdOrderByCreatedAtAsc(roomId)
                .stream()
                .map(chatMessageMapper::toDto)
                .toList();
    }

    public ChatMessageDto addMessage(Long roomId, String content, String username) {
        ChatRoom room = chatRoomRepository.findById(roomId).orElseThrow();
        User user = userRepository.findByUsername(username).orElseThrow();
        ChatMessage message = new ChatMessage();
        message.setRoom(room);
        message.setSender(user);
        message.setContent(content);
        message.setCreatedAt(LocalDateTime.now());
        ChatMessage saved = chatMessageRepository.save(message);
        auditService.audit("CHAT_MESSAGE", "roomId=" + roomId + " user=" + username);

        Task task = room.getTask();
        if (task != null) {
            Long taskId = task.getId();
            String msgText = "New chat message in task #" + taskId;
            if (taskId != null) {
                subscriptionService.notifySubscribers(SubscriptionType.TASK, taskId,
                        "CHAT_MESSAGE", msgText);
            }
        }

        return chatMessageMapper.toDto(saved);
    }
}

