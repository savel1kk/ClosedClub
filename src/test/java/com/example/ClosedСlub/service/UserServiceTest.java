package com.example.ClosedСlub.service;

import com.example.ClosedСlub.dto.UserCreateRequest;
import com.example.ClosedСlub.dto.UserResponse;
import com.example.ClosedСlub.dto.UserUpdateRequest;
import com.example.ClosedСlub.entity.User;
import com.example.ClosedСlub.exception.UserNotFoundException;
import com.example.ClosedСlub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void create_shouldSaveUserAndReturnResponse() {
        UserCreateRequest request = new UserCreateRequest();
        request.setName("Иванов Иван Иванович");

        User savedUser = new User("Иванов Иван Иванович");
        savedUser.setId(1L);

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse response = userService.create(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Иванов Иван Иванович", response.getName());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void getById_shouldReturnUser_whenExists() {
        User user = new User("Петров Петр Петрович");
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse response = userService.getById(1L);

        assertEquals("Петров Петр Петрович", response.getName());
    }

    @Test
    void getById_shouldThrowException_whenNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getById(99L));
    }

    @Test
    void getAll_shouldReturnListOfUserResponses() {
        User user1 = new User("Иванов Иван Иванович");
        user1.setId(1L);
        User user2 = new User("Петров Петр Петрович");
        user2.setId(2L);

        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        List<UserResponse> responses = userService.getAll();

        assertEquals(2, responses.size());
        assertEquals("Иванов Иван Иванович", responses.get(0).getName());
        assertEquals("Петров Петр Петрович", responses.get(1).getName());
    }

    @Test
    void update_shouldUpdateUserAndReturnResponse() {
        User existingUser = new User("Старое имя");
        existingUser.setId(1L);

        UserUpdateRequest updateRequest = new UserUpdateRequest();
        updateRequest.setName("Новое имя");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        UserResponse response = userService.update(1L, updateRequest);

        assertEquals("Новое имя", response.getName());
        assertEquals("Новое имя", existingUser.getName());
    }

    @Test
    void update_shouldThrowException_whenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.update(99L, new UserUpdateRequest()));
    }

    @Test
    void delete_shouldThrowException_whenUserNotFound() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.delete(99L));
    }
}

