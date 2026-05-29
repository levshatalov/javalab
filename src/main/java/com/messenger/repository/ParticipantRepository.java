package com.messenger.repository;

import com.messenger.entity.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ParticipantRepository extends JpaRepository<Participant, Long> {
    Optional<Participant> findByUserIdAndChatId(Long userId, Long chatId);
    void deleteByUserIdAndChatId(Long userId, Long chatId);
}
