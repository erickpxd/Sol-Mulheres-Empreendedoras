package com.sol.repository;

import com.sol.entity.ParticipantProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ParticipantProfileRepository extends JpaRepository<ParticipantProfile, UUID> {

    Optional<ParticipantProfile> findByUserId(UUID userId);

    Optional<ParticipantProfile> findByCpf(String cpf);

    boolean existsByCpf(String cpf);
}
