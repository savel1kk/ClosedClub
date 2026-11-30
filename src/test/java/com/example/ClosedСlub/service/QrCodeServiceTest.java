package com.example.ClosedСlub.service;

import com.example.ClosedСlub.dto.AccessByUUIDResponse;
import com.example.ClosedСlub.dto.QrCodeRequest;
import com.example.ClosedСlub.dto.QrCodeResponse;
import com.example.ClosedСlub.entity.QrCode;
import com.example.ClosedСlub.entity.User;
import com.example.ClosedСlub.exception.QrCodeNotFoundException;
import com.example.ClosedСlub.exception.UserNotFoundException;
import com.example.ClosedСlub.repository.QrCodeRepository;
import com.example.ClosedСlub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class QrCodeServiceTest {

    @Mock
    private QrCodeRepository qrCodeRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private QrCodeService qrCodeService;

    @Test
    void createQrCode_shouldDeactivateOldAndCreateNew() {
        User user = new User("Иванов Иван Иванович");
        user.setId(1L);

        QrCodeRequest request = new QrCodeRequest();
        request.setUserId(1L);

        QrCode oldQr = new QrCode();
        oldQr.setId(10L);
        oldQr.setActive(true);
        oldQr.setUser(user);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(qrCodeRepository.findByUserIdAndActiveTrue(1L)).thenReturn(Optional.of(oldQr));

        when(qrCodeRepository.save(any(QrCode.class))).thenAnswer(invocation -> {
            QrCode saved = invocation.getArgument(0);
            saved.setId(20L);
            return saved;
        });

        QrCodeResponse response = qrCodeService.createQrCode(request);

        assertNotNull(response);
        assertEquals(20L, response.getId());
        assertTrue(response.isActive());
        assertFalse(oldQr.isActive());
        verify(qrCodeRepository, times(2)).save(any(QrCode.class));
    }

    @Test
    void accessByQr_shouldReturnUserAndChangeUuid() {
        UUID qrCode = UUID.randomUUID();
        User user = new User("Иванов Иван Иванович");
        user.setId(1L);

        QrCode qrCode1 = new QrCode();
        qrCode1.setUuid(qrCode);
        qrCode1.setUser(user);

        when(qrCodeRepository.findByUuidAndActiveTrue(qrCode)).thenReturn(Optional.of(qrCode1));

        AccessByUUIDResponse response = qrCodeService.accessByQrCode(qrCode);

        assertEquals("Иванов Иван Иванович", response.getUserName());
        assertNotEquals(qrCode, qrCode1.getUuid());
        verify(qrCodeRepository, times(1)).save(qrCode1);
    }

    @Test
    void accessByQr_shouldThrowException_whenUuidNotFound() {
        UUID qrCode = UUID.randomUUID();
        when(qrCodeRepository.findByUuidAndActiveTrue(qrCode)).thenReturn(Optional.empty());

        assertThrows(QrCodeNotFoundException.class, () -> qrCodeService.accessByQrCode(qrCode));
    }

    @Test
    void createQrCode_shouldThrowException_whenUserNotFound() {
        QrCodeRequest request = new QrCodeRequest();
        request.setUserId(99L);

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> qrCodeService.createQrCode(request));
    }

    @Test
    void getById_shouldReturnQrCode_whenExists() {
        User user = new User("Иванов Иван Иванович");
        user.setId(1L);
        QrCode qrCode = new QrCode();
        qrCode.setId(10L);
        qrCode.setUuid(UUID.randomUUID());
        qrCode.setUser(user);

        when(qrCodeRepository.findById(10L)).thenReturn(Optional.of(qrCode));

        QrCodeResponse response = qrCodeService.getById(10L);

        assertEquals(10L, response.getId());
        assertEquals(1L, response.getUserId());
    }

    @Test
    void delete_shouldCallRepository_whenQrCodeExists() {
        when(qrCodeRepository.existsById(10L)).thenReturn(true);

        qrCodeService.delete(10L);

        verify(qrCodeRepository, times(1)).deleteById(10L);
    }

    @Test
    void delete_shouldThrowException_whenNotFound() {
        when(qrCodeRepository.existsById(99L)).thenReturn(false);

        assertThrows(QrCodeNotFoundException.class, () -> qrCodeService.delete(99L));
    }
}
