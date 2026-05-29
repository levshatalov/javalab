package com.messenger.service;

import com.messenger.dto.ChatDto;
import com.messenger.dto.CreateChatRequest;
import com.messenger.entity.Chat;
import com.messenger.entity.Participant;
import com.messenger.entity.User;
import com.messenger.repository.ChatRepository;
import com.messenger.repository.ParticipantRepository;
import com.messenger.repository.UserRepository;
import com.messenger.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatRepository chatRepository;

    @Mock
    private ParticipantRepository participantRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ChatService chatService;

    private User testUser;
    private Chat testChat;
    private Participant testParticipant;
    private CreateChatRequest createRequest;

    @BeforeEach
    void setUp() {
        testUser = TestDataFactory.createTestUser();
        testChat = TestDataFactory.createTestChat("GROUP", "Test Chat");
        testParticipant = TestDataFactory.createTestParticipant(testUser, testChat, "ADMIN");
        testChat.setParticipants(Set.of(testParticipant));

        createRequest = TestDataFactory.createTestCreateChatRequest();
    }

    @Test
    void findAll_shouldReturnAllChats() {
        when(chatRepository.findAll()).thenReturn(List.of(testChat));

        List<ChatDto> result = chatService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Test Chat");
    }

    @Test
    void findById_shouldReturnChat_whenExists() {
        when(chatRepository.findById(1L)).thenReturn(Optional.of(testChat));

        ChatDto result = chatService.findById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test Chat");
    }

    @Test
    void findById_shouldThrowException_whenNotFound() {
        when(chatRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.findById(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Chat not found");
    }

    @Test
    void create_shouldSaveChat() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(chatRepository.save(any(Chat.class))).thenReturn(testChat);
        when(participantRepository.save(any(Participant.class))).thenReturn(testParticipant);

        ChatDto result = chatService.create(createRequest, 1L);

        assertThat(result.getName()).isEqualTo("Test Chat");
        verify(chatRepository).save(any(Chat.class));
        verify(participantRepository, atLeastOnce()).save(any(Participant.class));
    }

    @Test
    void delete_shouldDeleteChat() {
        doNothing().when(chatRepository).deleteById(1L);

        chatService.delete(1L);

        verify(chatRepository).deleteById(1L);
    }
}
