package com.project.homefinder.feature.auth.splash;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.firebase.auth.FirebaseAuth;
import com.project.homefinder.R;
import com.project.homefinder.databinding.FragmentSplashBinding;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SplashFragment extends Fragment {

    @Inject
    SharedPreferences sharedPreferences;

    @Inject
    FirebaseAuth firebaseAuth;

    @Inject
    com.project.homefinder.core.data.repository.AuthRepository authRepository;

    private FragmentSplashBinding binding;
    private static final int SPLASH_DELAY_MS = 2000;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSplashBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Đợi 2 giây để hiển thị splash và điều hướng bằng NavController
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!isAdded()) return;

            NavController navController = Navigation.findNavController(view);
            boolean isFirstLaunch = sharedPreferences.getBoolean("is_first_launch", true);

            if (isFirstLaunch) {
                navController.navigate(R.id.action_splash_to_onboarding);
            } else {
                if (firebaseAuth.getCurrentUser() != null) {
                    com.project.homefinder.core.data.model.User sessionUser = authRepository.getCurrentUserSession();
                    String userRole = sessionUser != null ? sessionUser.getRole() : null;
                    if (com.project.homefinder.feature.auth.login.LoginFragment.isAdmin(userRole)) {
                        navController.navigate(R.id.action_splash_to_admin);
                    } else if (com.project.homefinder.feature.auth.login.LoginFragment.isLandlordUser(sessionUser)) {
                        navController.navigate(R.id.action_splash_to_landlord_dashboard);
                    } else {
                        navController.navigate(R.id.action_splash_to_home);
                    }
                } else {
                    navController.navigate(R.id.action_splash_to_login);
                }
            }
        }, SPLASH_DELAY_MS);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
