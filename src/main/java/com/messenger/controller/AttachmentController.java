package com.messenger.controller;

import com.messenger.dto.AttachmentDto;
import com.messenger.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/attachments")
@RequiredArgsConstructor
public class AttachmentController {
    private final AttachmentService attachmentService;

    @PostMapping("/message/{messageId}")
    public AttachmentDto create(@RequestBody AttachmentDto dto, @PathVariable Long messageId) {
        return attachmentService.create(dto, messageId);
    }
    @GetMapping("/message/{messageId}")
    public List<AttachmentDto> getByMessage(@PathVariable Long messageId) {
        return attachmentService.findByMessage(messageId);
    }
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        attachmentService.delete(id);
    }
}
