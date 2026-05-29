package com.messenger.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ParticipantDto {
    private Long userId;
    private String username;
    private Long chatId;
    private LocalDateTime joinedAt;
    private String roleInChat;
}
