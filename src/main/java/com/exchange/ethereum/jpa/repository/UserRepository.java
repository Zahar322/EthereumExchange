package com.exchange.ethereum.jpa.repository;

import com.exchange.ethereum.jpa.model.UserJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserJpa, Long> {

    Optional<UserJpa> findByTelegramId(Long telegramId);
}
