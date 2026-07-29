package com.sol.service;

import com.sol.TestFixtures;
import com.sol.entity.ParticipantProfile;
import com.sol.entity.Role;
import com.sol.entity.User;
import com.sol.exception.ConflictException;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.ParticipantProfileRepository;
import com.sol.security.AuthenticatedUserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParticipantProfileServiceTest {

    @Mock
    private ParticipantProfileRepository participantProfileRepository;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    @InjectMocks
    private ParticipantProfileService participantProfileService;

    @Test
    void createsProfileForCurrentUser() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        var request = TestFixtures.participantProfileRequest("12345678901");
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(participantProfileRepository.findByUserId(user.getId())).thenReturn(Optional.empty());
        when(participantProfileRepository.existsByCpf("12345678901")).thenReturn(false);
        when(participantProfileRepository.save(any(ParticipantProfile.class))).thenAnswer(invocation -> {
            ParticipantProfile profile = invocation.getArgument(0);
            profile.setId(UUID.randomUUID());
            return profile;
        });

        var response = participantProfileService.createForCurrentUser(request);

        assertThat(response.userId()).isEqualTo(user.getId());
        assertThat(response.cpf()).isEqualTo("12345678901");
        assertThat(response.aceiteLgpd()).isTrue();
    }

    @Test
    void blocksMoreThanOneProfileForUser() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        ParticipantProfile profile = TestFixtures.participantProfile(UUID.randomUUID(), user);
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(participantProfileRepository.findByUserId(user.getId())).thenReturn(Optional.of(profile));

        assertThatThrownBy(() -> participantProfileService.createForCurrentUser(
                TestFixtures.participantProfileRequest("12345678901")))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Participant profile already exists for this user");
    }

    @Test
    void blocksDuplicatedCpf() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(participantProfileRepository.findByUserId(user.getId())).thenReturn(Optional.empty());
        when(participantProfileRepository.existsByCpf("12345678901")).thenReturn(true);

        assertThatThrownBy(() -> participantProfileService.createForCurrentUser(
                TestFixtures.participantProfileRequest("12345678901")))
                .isInstanceOf(ConflictException.class)
                .hasMessage("CPF already registered");
    }

    @Test
    void updatesCurrentUserProfile() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        ParticipantProfile profile = TestFixtures.participantProfile(UUID.randomUUID(), user);
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(participantProfileRepository.findByUserId(user.getId())).thenReturn(Optional.of(profile));
        when(participantProfileRepository.findByCpf("98765432100")).thenReturn(Optional.empty());
        when(participantProfileRepository.save(profile)).thenReturn(profile);

        var response = participantProfileService.updateForCurrentUser(
                TestFixtures.participantProfileRequest("98765432100"));

        assertThat(response.cpf()).isEqualTo("98765432100");
        verify(participantProfileRepository).save(profile);
    }

    @Test
    void findForCurrentUserFailsWhenProfileDoesNotExist() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(participantProfileRepository.findByUserId(user.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> participantProfileService.findForCurrentUser())
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Participant profile not found for current user");
    }
}
