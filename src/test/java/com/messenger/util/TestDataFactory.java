package com.messenger.util;

import com.messenger.dto.AuthRequest;
import com.messenger.dto.CreateChatRequest;
import com.messenger.dto.CreateUserRequest;
import com.messenger.dto.SendMessageRequest;
import com.messenger.entity.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

public class TestDataFactory {

    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public static User createTestUser() {
        return User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password(passwordEncoder.encode("password123"))
                .roles(new HashSet<>())
                .build();
    }

    public static User createTestUser(Long id, String username, String email) {
        return User.builder()
                .id(id)
                .username(username)
                .email(email)
                .password(passwordEncoder.encode("password123"))
                .roles(new HashSet<>())
                .build();
    }

    public static Role createTestRole(String name) {
        return Role.builder()
                .id(1L)
                .name(name)
                .permissions(new HashSet<>())
                .build();
    }

    public static Permission createTestPermission(String name) {
        return Permission.builder()
                .id(1L)
                .name(name)
                .build();
    }

    public static Chat createTestChat(String type, String name) {
        return Chat.builder()
                .id(1L)
                .name(name)
                .type(type)
                .createdAt(LocalDateTime.now())
                .participants(new HashSet<>())
                .messages(new HashSet<>())
                .build();
    }

    public static Participant createTestParticipant(User user, Chat chat, String roleInChat) {
        return Participant.builder()
                .id(1L)
                .user(user)
                .chat(chat)
                .joinedAt(LocalDateTime.now())
                .roleInChat(roleInChat)
                .build();
    }

    public static Message createTestMessage(User sender, Chat chat, String content) {
        return Message.builder()
                .id(1L)
                .sender(sender)
                .chat(chat)
                .content(content)
                .sentAt(LocalDateTime.now())
                .attachments(new HashSet<>())
                .build();
    }

    public static Attachment createTestAttachment(Message message, String fileName, String fileUrl) {
        return Attachment.builder()
                .id(1L)
                .fileName(fileName)
                .fileUrl(fileUrl)
                .message(message)
                .build();
    }

    public static CreateUserRequest createTestCreateUserRequest() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("newuser");
        request.setEmail("newuser@example.com");
        request.setPassword("password123");
        return request;
    }

    public static AuthRequest createTestAuthRequest() {
        AuthRequest request = new AuthRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        request.setEmail("test@example.com");
        return request;
    }

    public static CreateChatRequest createTestCreateChatRequest() {
        CreateChatRequest request = new CreateChatRequest();
        request.setName("Test Chat");
        request.setType("GROUP");
        request.setParticipantIds(List.of(1L, 2L));
        return request;
    }

    public static SendMessageRequest createTestSendMessageRequest(Long chatId) {
        SendMessageRequest request = new SendMessageRequest();
        request.setChatId(chatId);
        request.setContent("Hello, world!");
        return request;
    }
}
