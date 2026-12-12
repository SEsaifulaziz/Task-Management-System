package com.devsaif.task.management.repository;

import com.devsaif.task.management.entity.PlatformRole;
import com.devsaif.task.management.entity.UserEntity;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private UserEntity newUser(String email) {
        return UserEntity.builder()
                .name("Ali")
                .email(email)
                .passwordHash("@#^@%dfgsdfgsfsdfg;sdj';sdfgsdfgsgsdf")
                .build();
    }

    @Test
    void shouldSetDefaultRoleAndTimestampsOnSave() {
        UserEntity saved = userRepository.saveAndFlush(newUser("Ali@example.com"));

        assertNotNull(saved.getId());
        assertEquals(PlatformRole.ROLE_USER, saved.getPlatformRole());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
    }

    @Test
    void shouldNormalizeEmailOnSave() {
        userRepository.saveAndFlush(newUser("  ALI@Example.COM  "));

        assertTrue(userRepository.findByEmail("ali@example.com").isPresent());
        assertTrue(userRepository.existsByEmail("ali@example.com"));
    }

    @Test
    void shouldRejectDuplicateEmail() {
        userRepository.saveAndFlush(newUser("sara@gmail.com"));

        assertThrows(DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(newUser("sara@gmail.com")));
    }

}