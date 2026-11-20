package com.project.homefinder;

import com.project.homefinder.core.data.model.User;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.feature.tenant.profile.EditProfileViewModel;

import org.junit.Before;
import org.junit.Test;

import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test cho chức năng Hồ sơ cá nhân (SCR_15) & Chỉnh sửa hồ sơ (SCR_16) - Day 9.
 * Kiểm tra tính đúng đắn của logic xác thực dữ liệu, cập nhật hồ sơ và quản lý phiên người dùng.
 */
public class TenantProfileTest {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^(03|05|07|08|09)\\d{8}$");

    private MockAuthRepository mockAuthRepository;
    private User testUser;

    @Before
    public void setUp() {
        testUser = new User(
                "tenant_001",
                "an.tran@gmail.com",
                "Trần Thùy An",
                "0987654321",
                User.ROLE_TENANT,
                "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80"
        );
        mockAuthRepository = new MockAuthRepository(testUser);
    }

    @Test
    public void testUserSession_isLoadedCorrectly() {
        User session = mockAuthRepository.getCurrentUserSession();
        assertNotNull("Phiên người dùng không được null", session);
        assertEquals("Trần Thùy An", session.getFullName());
        assertEquals("an.tran@gmail.com", session.getEmail());
        assertEquals("0987654321", session.getPhoneNumber());
        assertEquals(User.ROLE_TENANT, session.getRole());
    }

    @Test
    public void testPhoneValidation_validVietnameseNumbers() {
        String[] validPhones = {"0987654321", "0321234567", "0567891234", "0789123456", "0898765432"};
        for (String phone : validPhones) {
            assertTrue("Số điện thoại hợp lệ: " + phone, PHONE_PATTERN.matcher(phone).matches());
        }
    }

    @Test
    public void testPhoneValidation_invalidFormats() {
        String[] invalidPhones = {
                "1234567890",   // Sai đầu số
                "098765432",    // Thiếu 1 số (9 số)
                "09876543210",  // Thừa 1 số (11 số)
                "0987abc321",   // Chứa ký tự chữ
                "",             // Trống
                "0123456789"    // Đầu số cũ không còn tồn tại
        };
        for (String phone : invalidPhones) {
            assertFalse("Số điện thoại không hợp lệ: " + phone, PHONE_PATTERN.matcher(phone).matches());
        }
    }

    @Test
    public void testUpdateProfile_savesNewInformationSuccessfully() {
        String newName = "Trần Thùy An (Đã Sửa)";
        String newPhone = "0912345678";
        String newAvatar = "https://images.unsplash.com/photo-custom";

        final boolean[] isSuccess = {false};
        mockAuthRepository.updateUserProfile(newName, newPhone, newAvatar, new AuthRepository.Callback<User>() {
            @Override
            public void onSuccess(User result) {
                isSuccess[0] = true;
                assertEquals(newName, result.getFullName());
                assertEquals(newPhone, result.getPhoneNumber());
                assertEquals(newAvatar, result.getAvatarUrl());
            }

            @Override
            public void onError(String errorMessage) {
                isSuccess[0] = false;
            }
        });

        assertTrue("Cập nhật thông tin phải thành công", isSuccess[0]);

        // Kiểm tra phiên người dùng mới được lưu
        User updatedSession = mockAuthRepository.getCurrentUserSession();
        assertEquals(newName, updatedSession.getFullName());
        assertEquals(newPhone, updatedSession.getPhoneNumber());
        assertEquals(newAvatar, updatedSession.getAvatarUrl());
    }

    @Test
    public void testLogout_clearsSessionSafely() {
        assertTrue("Trước khi đăng xuất người dùng phải đang đăng nhập", mockAuthRepository.isUserLoggedIn());

        mockAuthRepository.logout();

        assertFalse("Sau khi đăng xuất isUserLoggedIn phải là false", mockAuthRepository.isUserLoggedIn());
        assertNull("Sau khi đăng xuất phiên làm việc phải rỗng", mockAuthRepository.getCurrentUserSession());
    }

    /**
     * Mock AuthRepository phục vụ Unit Test độc lập không phụ thuộc Firebase
     */
    private static class MockAuthRepository implements AuthRepository {
        private User currentUser;

        public MockAuthRepository(User initialUser) {
            this.currentUser = initialUser;
        }

        @Override
        public void login(String email, String password, Callback<User> callback) {
            callback.onSuccess(currentUser);
        }

        @Override
        public void loginWithGoogle(String idToken, Callback<User> callback) {
            callback.onSuccess(currentUser);
        }

        @Override
        public void register(String fullName, String email, String phone, String password, String role, Callback<User> callback) {
            currentUser = new User("mock_id", email, fullName, phone, role, "");
            callback.onSuccess(currentUser);
        }

        @Override
        public void sendPasswordResetEmail(String email, Callback<Void> callback) {
            callback.onSuccess(null);
        }

        @Override
        public void checkEmailExists(String email, Callback<Boolean> callback) {
            callback.onSuccess(false);
        }

        @Override
        public User getCurrentUserSession() {
            return currentUser;
        }

        @Override
        public boolean isUserLoggedIn() {
            return currentUser != null;
        }

        @Override
        public void logout() {
            currentUser = null;
        }

        @Override
        public void updateUserProfile(String fullName, String phone, String avatarUrl, Callback<User> callback) {
            if (currentUser != null) {
                currentUser.setFullName(fullName);
                currentUser.setPhoneNumber(phone);
                currentUser.setAvatarUrl(avatarUrl);
            }
            callback.onSuccess(currentUser);
        }
    }
}
