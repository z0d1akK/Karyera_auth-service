package com.zodiakk.authservice.user.service;

import com.zodiakk.authservice.auth.repository.AuthCredentialRepository;
import com.zodiakk.authservice.auth.repository.RefreshTokenRepository;
import com.zodiakk.authservice.common.exception.ErrorMessages;
import com.zodiakk.authservice.integration.employee.dto.EmployeeAccountUnlinkedEvent;
import com.zodiakk.authservice.integration.employee.repository.ProcessedEventRepository;
import com.zodiakk.authservice.user.entity.AccountDeletionStatus;
import com.zodiakk.authservice.user.entity.User;
import com.zodiakk.authservice.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserDeletionCompletionService {

    private final UserRepository userRepository;

    private final AuthCredentialRepository credentialRepository;

    private final RefreshTokenRepository refreshTokenRepository;

    private final ProcessedEventRepository processedEventRepository;

    @Transactional
    public void completeDeletion(UUID eventId, EmployeeAccountUnlinkedEvent event) {
        Objects.requireNonNull(eventId, "eventId is required");
        Objects.requireNonNull(event, "event is required");
        Objects.requireNonNull(event.userId(), "userId is required");
        Objects.requireNonNull(event.employeeId(), "employeeId is required");

        User user = userRepository.findByIdForUpdate(event.userId()).orElse(null);

        if (user == null) {
            log.warn("Skip deletion completion, user {} is already absent", event.userId());
            return;
        }

        if (!Objects.equals(user.getEmployeeId(), event.employeeId())) {
            log.warn(
                    "Skip deletion completion, employee id mismatch for user {}: {}",
                    event.userId(),
                    ErrorMessages.EMPLOYEE_ID_MISMATCH.formatted(event.userId())
            );
            return;
        }

        int registered = processedEventRepository.registerIfAbsent(eventId);

        if (registered == 0) {
            return;
        }

        if (user.getDeletionStatus() == AccountDeletionStatus.DELETED) {
            return;
        }

        if (user.getDeletionStatus() != AccountDeletionStatus.DELETING) {
            log.warn(
                    "Skip deletion completion, user {} is not DELETING ({})",
                    user.getId(),
                    user.getDeletionStatus()
            );
            return;
        }

        refreshTokenRepository.deleteAllByUserId(user.getId());
        credentialRepository.deleteByUserId(user.getId());

        user.setActive(false);
        user.setDeletionStatus(AccountDeletionStatus.DELETED);

        userRepository.flush();
    }
}