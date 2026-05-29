package com.messenger.repository;

import com.messenger.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    Page<Message> findByChatIdOrderBySentAtDesc(Long chatId, Pageable pageable);
    List<Message> findByChatId(Long chatId);
}
