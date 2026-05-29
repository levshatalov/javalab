package com.messenger.service;

import com.messenger.dto.MessageDto;
import com.messenger.dto.SendMessageRequest;
import com.messenger.entity.Chat;
import com.messenger.entity.Message;
import com.messenger.entity.User;
import com.messenger.repository.ChatRepository;
import com.messenger.repository.MessageRepository;
import com.messenger.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChatRepository chatRepository;

    @Transactional
    public MessageDto sendMessage(SendMessageRequest request, Long senderId) {
        User sender = userRepository.findById(senderId).orElseThrow();
        Chat chat = chatRepository.findById(request.getChatId()).orElseThrow();
        Message message = Message.builder()
                .sender(sender)
                .chat(chat)
                .content(request.getContent())
                .sentAt(LocalDateTime.now())
                .build();
        Message saved = messageRepository.save(message);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<MessageDto> getMessagesByChat(Long chatId, int page, int size) {
        Page<Message> pageResult = messageRepository.findByChatIdOrderBySentAtDesc(
                chatId, PageRequest.of(page, size, Sort.by("sentAt").descending()));
        return pageResult.getContent().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public void deleteMessage(Long messageId) {
        messageRepository.deleteById(messageId);
    }

    private MessageDto toDto(Message msg) {
        MessageDto dto = new MessageDto();
        dto.setId(msg.getId());
        dto.setSenderId(msg.getSender().getId());
        dto.setSenderUsername(msg.getSender().getUsername());
        dto.setChatId(msg.getChat().getId());
        dto.setContent(msg.getContent());
        dto.setSentAt(msg.getSentAt());
        dto.setAttachments(null); // для простоты
        return dto;
    }
}
