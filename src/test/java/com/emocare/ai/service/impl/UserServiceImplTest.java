package com.emocare.ai.service.impl;

import com.emocare.ai.dto.request.UpdateProfileRequest;
import com.emocare.ai.entity.User;
import com.emocare.ai.enums.Gender;
import com.emocare.ai.mapper.UserMapper;
import com.emocare.ai.service.MinIOService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private MinIOService minIOService;

    @InjectMocks
    private UserServiceImpl userService;

    private User existing;

    @BeforeEach
    void setUp() {
        existing = new User();
        existing.setId(1L);
        existing.setUsername("alice");
        when(userMapper.selectById(1L)).thenReturn(existing);
    }

    @Test
    void updateProfile_writesGenderAsNumericCode() {
        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setGender(Gender.MALE);
        req.setBio("hi");
        req.setCity("Beijing");

        User updated = userService.updateProfile(1L, req);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(captor.capture());
        User saved = captor.getValue();
        assertEquals(1, saved.getGender());
        assertEquals("hi", saved.getBio());
        assertEquals("Beijing", saved.getCity());
        assertNotNull(updated);
    }

    @Test
    void updateProfile_supportsUndefinedAndFemale() {
        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setGender(Gender.FEMALE);

        userService.updateProfile(1L, req);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(captor.capture());
        assertEquals(2, captor.getValue().getGender());
    }

    @Test
    void updateProfile_skipsNullGender() {
        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setBio("only bio");

        userService.updateProfile(1L, req);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(captor.capture());
        // existing.gender 是 null,应保持 null
        assertEquals(null, captor.getValue().getGender());
        assertEquals("only bio", captor.getValue().getBio());
    }
}
