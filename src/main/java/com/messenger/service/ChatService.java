package com.messenger.service;

import com.messenger.dto.ChatDto;
import com.messenger.dto.CreateChatRequest;
import com.messenger.dto.ParticipantDto;
import com.messenger.entity.Chat;
import com.messenger.entity.Participant;
import com.messenger.entity.User;
import com.messenger.repository.ChatRepository;
import com.messenger.repository.ParticipantRepository;
import com.messenger.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatRepository chatRepository;
    private final ParticipantRepository participantRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ChatDto> findAll() {
        return chatRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ChatDto findById(Long id) {
        Chat chat = chatRepository.findById(id).orElseThrow(() -> new RuntimeException("Chat not found"));
        return toDto(chat);
    }

    @Transactional
    public ChatDto create(CreateChatRequest request, Long creatorId) {
        User creator = userRepository.findById(creatorId).orElseThrow();
        Chat chat = Chat.builder()
                .name(request.getName())
                .type(request.getType())
                .createdAt(LocalDateTime.now())
                .build();
        Chat saved = chatRepository.save(chat);
        // Добавляем создателя как участника с ролью ADMIN
        Participant participant = Participant.builder()
                .user(creator)
                .chat(saved)
                .joinedAt(LocalDateTime.now())
                .roleInChat("ADMIN")
                .build();
        participantRepository.save(participant);
        // Добавляем остальных участников
        if (request.getParticipantIds() != null) {
            for (Long userId : request.getParticipantIds()) {
                if (!userId.equals(creatorId)) {
                    User user = userRepository.findById(userId).orElseThrow();
                    Participant p = Participant.builder()
                            .user(user)
                            .chat(saved)
                            .joinedAt(LocalDateTime.now())
                            .roleInChat("MEMBER")
                            .build();
                    participantRepository.save(p);
                }
            }
        }
        return toDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        chatRepository.deleteById(id);
    }

    private ChatDto toDto(Chat chat) {
        ChatDto dto = new ChatDto();
        dto.setId(chat.getId());
        dto.setName(chat.getName());
        dto.setType(chat.getType());
        dto.setCreatedAt(chat.getCreatedAt());
        List<ParticipantDto> participantDtos = chat.getParticipants().stream()
                .map(p -> {
                    ParticipantDto pd = new ParticipantDto();
                    pd.setUserId(p.getUser().getId());
                    pd.setUsername(p.getUser().getUsername());
                    pd.setChatId(p.getChat().getId());
                    pd.setJoinedAt(p.getJoinedAt());
                    pd.setRoleInChat(p.getRoleInChat());
                    return pd;
                })
                .collect(Collectors.toList());
        dto.setParticipants(participantDtos);
        return dto;
    }
}
