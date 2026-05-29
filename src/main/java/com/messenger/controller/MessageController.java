package com.messenger.controller;

import com.messenger.dto.MessageDto;
import com.messenger.dto.SendMessageRequest;
import com.messenger.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {
    private final MessageService messageService;

    @PostMapping
    public MessageDto send(@Valid @RequestBody SendMessageRequest request,
                           @AuthenticationPrincipal UserDetails currentUser) {
        Long userId = 1L; // заглушка
        return messageService.sendMessage(request, userId);
    }

    @GetMapping("/chat/{chatId}")
    public List<MessageDto> getByChat(@PathVariable Long chatId,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "20") int size) {
        return messageService.getMessagesByChat(chatId, page, size);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        messageService.deleteMessage(id);
    }
}
