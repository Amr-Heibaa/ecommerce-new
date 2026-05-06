package org.example.ecommerce.user;


import org.example.ecommerce.common.exception.BusinessException;
import org.example.ecommerce.user.dto.RegisterRequest;
import org.example.ecommerce.user.dto.UserResponse;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks UserService userService;

    private RegisterRequest validRequest() {
        RegisterRequest r = new RegisterRequest();
        r.setFirstName("Alice");
        r.setLastName("Smith");
        r.setEmail("alice@example.com");
        r.setPassword("SecurePass1");
        r.setPhone("+1234567890");
        return r;
    }

    @Test
    void register_success() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            // simulate DB-assigned ID
            return User.builder()
                    .id(1L).email(u.getEmail())
                    .firstName(u.getFirstName()).lastName(u.getLastName())
                    .password(u.getPassword()).role(UserRole.CUSTOMER).enabled(true)
                    .build();
        });

        UserResponse result = userService.register(validRequest());

        assertThat(result.getEmail()).isEqualTo("alice@example.com");
        assertThat(result.getFullName()).isEqualTo("Alice Smith");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_duplicateEmail_throws() {
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(validRequest()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Email already in use");

        verify(userRepository, never()).save(any());
    }

    @Test
    void loadUserByUsername_notFound_throws() {
        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.loadUserByUsername("unknown@test.com"))
                .isInstanceOf(org.springframework.security.core.userdetails.UsernameNotFoundException.class);
    }
}