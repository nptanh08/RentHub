package com.project.homefinder;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.project.homefinder.core.util.CloudinaryHelper;

import dagger.hilt.android.HiltAndroidApp;

@HiltAndroidApp
public class RentHubApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Khởi tạo dịch vụ lưu trữ ảnh Cloudinary
        CloudinaryHelper.init(this);

        // Nạp và áp dụng cấu hình Giao diện (Theme / Dark Mode) & Ngôn ngữ (Language)
        applyPersistedThemeAndLanguage();
    }

    private void applyPersistedThemeAndLanguage() {
        SharedPreferences prefs = getSharedPreferences("renthub_prefs", Context.MODE_PRIVATE);

        // 1. Áp dụng Giao diện (Theme)
        int themeIdx = prefs.getInt("pref_app_theme_idx", 0);
        if (themeIdx == 1) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else if (themeIdx == 0) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }

        // 2. Áp dụng Ngôn ngữ (Language)
        int langIdx = prefs.getInt("pref_app_language_idx", 0);
        String langTag = (langIdx == 1) ? "en" : "vi";
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langTag));
    }
}
