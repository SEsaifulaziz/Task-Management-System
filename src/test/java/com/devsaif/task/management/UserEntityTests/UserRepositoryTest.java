package com.devsaif.task.management.UserEntityTests;

import com.devsaif.task.management.entity.PlatformRole;
import com.devsaif.task.management.entity.UserEntity;
import com.devsaif.task.management.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private UserEntity newUser(String email){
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


}
