package com.messenger.controller;

import com.messenger.dto.ChatDto;
import com.messenger.dto.CreateChatRequest;
import com.messenger.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chatService;

    @GetMapping
    public List<ChatDto> getAll() {
        return chatService.findAll();
    }

    @GetMapping("/{id}")
    public ChatDto getById(@PathVariable Long id) {
        return chatService.findById(id);
    }

    @PostMapping
    public ChatDto create(@Valid @RequestBody CreateChatRequest request,
                          @AuthenticationPrincipal UserDetails currentUser) {
        Long userId = Long.valueOf(currentUser.getUsername()); // упрощённо, лучше через отдельный сервис
        return chatService.create(request, 1L); // временно хардкод, замените на реальный ID
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        chatService.delete(id);
    }
}
