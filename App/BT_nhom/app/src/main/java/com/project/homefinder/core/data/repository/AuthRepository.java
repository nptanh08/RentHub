package com.project.homefinder.core.data.repository;

import com.project.homefinder.core.data.model.User;

public interface AuthRepository {

    interface Callback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }

    void login(String email, String password, Callback<User> callback);

    void loginWithGoogle(String idToken, Callback<User> callback);

    void register(String fullName, String email, String phone, String password, String role, Callback<User> callback);

    void sendPasswordResetEmail(String email, Callback<Void> callback);

    void checkEmailExists(String email, Callback<Boolean> callback);

    User getCurrentUserSession();

    boolean isUserLoggedIn();

    void logout();

    void updateUserProfile(String fullName, String phone, String avatarUrl, Callback<User> callback);
}
