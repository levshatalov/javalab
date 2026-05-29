package com.messenger.service;

import com.messenger.dto.AttachmentDto;
import com.messenger.entity.Attachment;
import com.messenger.entity.Message;
import com.messenger.repository.AttachmentRepository;
import com.messenger.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttachmentService {
    private final AttachmentRepository attachmentRepository;
    private final MessageRepository messageRepository;

    public AttachmentDto create(AttachmentDto dto, Long messageId) {
        Message message = messageRepository.findById(messageId).orElseThrow();
        Attachment attachment = Attachment.builder()
                .fileName(dto.getFileName())
                .fileUrl(dto.getFileUrl())
                .message(message)
                .build();
        Attachment saved = attachmentRepository.save(attachment);
        return toDto(saved);
    }

    public List<AttachmentDto> findByMessage(Long messageId) {
        return attachmentRepository.findByMessageId(messageId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public void delete(Long id) {
        attachmentRepository.deleteById(id);
    }

    private AttachmentDto toDto(Attachment a) {
        AttachmentDto dto = new AttachmentDto();
        dto.setId(a.getId());
        dto.setFileName(a.getFileName());
        dto.setFileUrl(a.getFileUrl());
        dto.setMessageId(a.getMessage().getId());
        return dto;
    }
}
