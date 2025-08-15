package com.devsuperior.dsmovie.services;

import com.devsuperior.dsmovie.entities.UserEntity;
import com.devsuperior.dsmovie.projections.UserDetailsProjection;
import com.devsuperior.dsmovie.repositories.UserRepository;
import com.devsuperior.dsmovie.utils.CustomUserUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@ContextConfiguration
public class UserServiceTests {

	@InjectMocks
	private UserService service;

    @Mock
    private UserRepository repository;

    @Mock
    private CustomUserUtil userUtil;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
	@Test
	public void authenticatedShouldReturnUserEntityWhenUserExists() {
        String username = "testuser";
        UserEntity user = new UserEntity();
        user.setUsername(username);

        when(userUtil.getLoggedUsername()).thenReturn(username);
        when(repository.findByUsername(username)).thenReturn(Optional.of(user));

        UserEntity result = service.authenticated();

        assertNotNull(result);
        assertEquals(username, result.getUsername());
	}

	@Test
	public void authenticatedShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExists() {
        String username = "notfound";
        when(userUtil.getLoggedUsername()).thenReturn(username);
        when(repository.findByUsername(username)).thenReturn(Optional.empty());

        Assertions.assertThrows(UsernameNotFoundException.class, () -> {
            service.authenticated();
        });
	}

	@Test
	public void loadUserByUsernameShouldReturnUserDetailsWhenUserExists() {
            String username = "testuser";
            String password = "123456";
            Long roleId = 1L;
            String authority = "ROLE_USER";

            UserDetailsProjection projection = mock(UserDetailsProjection.class);
            when(projection.getUsername()).thenReturn(username);
            when(projection.getPassword()).thenReturn(password);
            when(projection.getRoleId()).thenReturn(roleId);
            when(projection.getAuthority()).thenReturn(authority);

            when(repository.searchUserAndRolesByUsername(username)).thenReturn(List.of(projection));

            UserEntity result = (UserEntity) service.loadUserByUsername(username);

            assertNotNull(result);
            assertEquals(username, result.getUsername());
            assertEquals(password, result.getPassword());
            assertFalse(result.getRoles().isEmpty());
            assertEquals(authority, result.getRoles().iterator().next().getAuthority());

    }

	@Test
	public void loadUserByUsernameShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExists() {

        String username = "notfound";
        when(repository.searchUserAndRolesByUsername(username)).thenReturn(List.of());

        assertThrows(UsernameNotFoundException.class, () -> {
            service.loadUserByUsername(username);
        });
    }
}
