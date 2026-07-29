package com.sol.service;

import com.sol.TestFixtures;
import com.sol.entity.Role;
import com.sol.entity.User;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.UserRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    @Mock
    private ParticipantProfileService participantProfileService;

    @InjectMocks
    private UserService userService;

    @Test
    void findsUserEntityById() {
        UUID id = UUID.randomUUID();
        User user = TestFixtures.user(id, "maria@example.com", Role.CLIENT);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        assertThat(userService.findEntityById(id)).isEqualTo(user);
    }

    @Test
    void findUserEntityByIdFailsWhenUserDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findEntityById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found");
    }

    @Test
    void getsCurrentUserWithParticipantProfile() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        var profile = TestFixtures.participantProfile(UUID.randomUUID(), user);
        var profileResponse = new ParticipantProfileService(null, null).toResponse(profile);
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(participantProfileService.findOptionalByUser(user)).thenReturn(Optional.of(profile));
        when(participantProfileService.toResponse(profile)).thenReturn(profileResponse);

        var response = userService.getCurrentUser();

        assertThat(response.id()).isEqualTo(user.getId());
        assertThat(response.email()).isEqualTo("maria@example.com");
        assertThat(response.participantProfile()).isEqualTo(profileResponse);
    }

    @Test
    void getsCurrentUserWithoutParticipantProfile() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(participantProfileService.findOptionalByUser(user)).thenReturn(Optional.empty());

        var response = userService.getCurrentUser();

        assertThat(response.participantProfile()).isNull();
    }

    @Test
    void mapsUserToResponse() {
        User user = TestFixtures.user(UUID.randomUUID(), "admin@example.com", Role.ADMIN);

        var response = userService.toResponse(user);

        assertThat(response.id()).isEqualTo(user.getId());
        assertThat(response.email()).isEqualTo("admin@example.com");
        assertThat(response.role()).isEqualTo(Role.ADMIN);
    }
}
