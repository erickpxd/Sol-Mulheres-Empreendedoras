package com.sol.repository;

import com.sol.entity.SocioEconomicQuestionnaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SocioEconomicQuestionnaireRepository extends JpaRepository<SocioEconomicQuestionnaire, UUID> {

    boolean existsByEnrollmentId(UUID enrollmentId);
}
