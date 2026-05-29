package com.messenger.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "attachments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attachment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    private String fileUrl; // ссылка на хранилище (в демо просто строка)

    @ManyToOne
    @JoinColumn(name = "message_id", nullable = false)
    private Message message;
}
