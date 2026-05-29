package com.messenger.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ChatDto {
    private Long id;
    private String name;
    private String type;
    private LocalDateTime createdAt;
    private List<ParticipantDto> participants;
}
