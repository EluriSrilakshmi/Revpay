package com.revpay.service;

import com.revpay.dao.IUserDao;
import com.revpay.enums.UserRole;
import com.revpay.enums.UserStatus;
import com.revpay.model.User;
import com.revpay.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserServiceImpl.
 * Uses Mockito to mock the DAO layer.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private IUserDao userDao;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() throws Exception {
        userService = new UserServiceImpl();
        // Inject mock DAO using reflection
        Field daoField = UserServiceImpl.class.getDeclaredField("userDao");
        daoField.setAccessible(true);
        daoField.set(userService, userDao);
    }

    // ==================== createUser Tests ====================

    @Test
    @DisplayName("createUser - Success")
    void createUser_Success() {
        User user = createTestUser(1L, "John Doe", "john@test.com", "1234567890");

        doNothing().when(userDao).save(any(User.class));

        assertDoesNotThrow(() -> userService.createUser(user));
        verify(userDao, times(1)).save(user);
    }

    @Test
    @DisplayName("createUser - Null user throws exception")
    void createUser_NullUser_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(null));
        assertEquals("User cannot be null", exception.getMessage());
        verify(userDao, never()).save(any());
    }

    @Test
    @DisplayName("createUser - Missing role throws exception")
    void createUser_MissingRole_ThrowsException() {
        User user = new User();
        user.setUserId(1L);
        user.setStatus(UserStatus.ACTIVE);
        // role is null

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user));
        assertEquals("UserRole is required", exception.getMessage());
    }

    // ==================== getById Tests ====================

    @Test
    @DisplayName("getById - Success")
    void getById_Success() {
        User expected = createTestUser(1L, "John Doe", "john@test.com", "1234567890");
        when(userDao.findById(1L)).thenReturn(expected);

        User result = userService.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getUserId());
        assertEquals("John Doe", result.getFullName());
        verify(userDao, times(1)).findById(1L);
    }

    @Test
    @DisplayName("getById - User not found returns null")
    void getById_NotFound_ReturnsNull() {
        when(userDao.findById(999L)).thenReturn(null);

        User result = userService.getById(999L);

        assertNull(result);
        verify(userDao, times(1)).findById(999L);
    }

    @Test
    @DisplayName("getById - Null ID throws exception")
    void getById_NullId_ThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.getById(null));
        assertEquals("UserId cannot be null", exception.getMessage());
    }

    // ==================== getByEmail Tests ====================

    @Test
    @DisplayName("getByEmail - Success")
    void getByEmail_Success() {
        User expected = createTestUser(1L, "Jane Doe", "jane@test.com", "0987654321");
        when(userDao.findByEmailOrPhone("jane@test.com")).thenReturn(expected);

        User result = userService.getByEmail("jane@test.com");

        assertNotNull(result);
        assertEquals("jane@test.com", result.getEmail());
    }

    @Test
    @DisplayName("getByEmail - Empty email throws exception")
    void getByEmail_Empty_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> userService.getByEmail(""));
        assertThrows(IllegalArgumentException.class, () -> userService.getByEmail("  "));
        assertThrows(IllegalArgumentException.class, () -> userService.getByEmail(null));
    }

    // ==================== getAllUsers Tests ====================

    @Test
    @DisplayName("getAllUsers - Returns list")
    void getAllUsers_Success() {
        List<User> expected = Arrays.asList(
                createTestUser(1L, "User 1", "user1@test.com", "111"),
                createTestUser(2L, "User 2", "user2@test.com", "222"));
        when(userDao.findAll()).thenReturn(expected);

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        verify(userDao, times(1)).findAll();
    }

    // ==================== updateUser Tests ====================

    @Test
    @DisplayName("updateUser - Success")
    void updateUser_Success() {
        User user = createTestUser(1L, "Updated Name", "updated@test.com", "999");
        doNothing().when(userDao).update(any(User.class));

        assertDoesNotThrow(() -> userService.updateUser(user));
        verify(userDao, times(1)).update(user);
    }

    @Test
    @DisplayName("updateUser - Null user throws exception")
    void updateUser_NullUser_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(null));
    }

    // ==================== updateStatus Tests ====================

    @Test
    @DisplayName("updateStatus - Success")
    void updateStatus_Success() {
        doNothing().when(userDao).updateStatus(1L, "LOCKED");

        userService.updateStatus(1L, UserStatus.LOCKED);

        verify(userDao, times(1)).updateStatus(1L, "LOCKED");
    }

    // ==================== deleteUser Tests ====================

    @Test
    @DisplayName("deleteUser - Success")
    void deleteUser_Success() {
        doNothing().when(userDao).deleteById(1L);

        userService.deleteUser(1L);

        verify(userDao, times(1)).deleteById(1L);
    }

    // ==================== Helper Methods ====================

    private User createTestUser(Long id, String name, String email, String phone) {
        User user = new User();
        user.setUserId(id);
        user.setFullName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setRole(UserRole.PERSONAL);
        user.setStatus(UserStatus.ACTIVE);
        return user;
    }
}
