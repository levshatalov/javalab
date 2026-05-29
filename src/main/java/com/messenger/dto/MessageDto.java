package com.messenger.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MessageDto {
    private Long id;
    private Long senderId;
    private String senderUsername;
    private Long chatId;
    private String content;
    private LocalDateTime sentAt;
    private List<AttachmentDto> attachments;
}
