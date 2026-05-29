package com.messenger.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class CreateChatRequest {
    private String name;
    @NotBlank
    private String type; // "PRIVATE" или "GROUP"
    private List<Long> participantIds; // ID пользователей, кого добавить в чат
}
