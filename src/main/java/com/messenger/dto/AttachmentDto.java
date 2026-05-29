package com.messenger.dto;

import lombok.Data;

@Data
public class AttachmentDto {
    private Long id;
    private String fileName;
    private String fileUrl;
    private Long messageId;
}
