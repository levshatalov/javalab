package com.messenger.service;

import com.messenger.dto.MessageDto;
import com.messenger.dto.SendMessageRequest;
import com.messenger.entity.Chat;
import com.messenger.entity.Message;
import com.messenger.entity.User;
import com.messenger.repository.ChatRepository;
import com.messenger.repository.MessageRepository;
import com.messenger.repository.UserRepository;
import com.messenger.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ChatRepository chatRepository;

    @InjectMocks
    private MessageService messageService;

    private User testUser;
    private Chat testChat;
    private Message testMessage;
    private SendMessageRequest sendRequest;

    @BeforeEach
    void setUp() {
        testUser = TestDataFactory.createTestUser();
        testChat = TestDataFactory.createTestChat("GROUP", "Test Chat");
        testMessage = TestDataFactory.createTestMessage(testUser, testChat, "Hello!");
        sendRequest = TestDataFactory.createTestSendMessageRequest(1L);
    }

    @Test
    void sendMessage_shouldSaveAndReturnMessage() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(chatRepository.findById(1L)).thenReturn(Optional.of(testChat));
        when(messageRepository.save(any(Message.class))).thenReturn(testMessage);

        MessageDto result = messageService.sendMessage(sendRequest, 1L);

        assertThat(result.getContent()).isEqualTo("Hello!");
        assertThat(result.getSenderId()).isEqualTo(1L);
        verify(messageRepository).save(any(Message.class));
    }

    @Test
    void getMessagesByChat_shouldReturnPageOfMessages() {
        Page<Message> messagePage = new PageImpl<>(List.of(testMessage));
        when(messageRepository.findByChatIdOrderBySentAtDesc(eq(1L), any(PageRequest.class)))
                .thenReturn(messagePage);

        List<MessageDto> result = messageService.getMessagesByChat(1L, 0, 20);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getContent()).isEqualTo("Hello!");
    }

    @Test
    void deleteMessage_shouldDeleteMessage() {
        doNothing().when(messageRepository).deleteById(1L);

        messageService.deleteMessage(1L);

        verify(messageRepository).deleteById(1L);
    }
}
