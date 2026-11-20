package com.project.homefinder.feature.auth.forgot;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseFragment;
import com.project.homefinder.databinding.FragmentOtpVerificationBinding;

import java.util.Locale;
import java.util.Random;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * SCR_05B: Bước 2 - Màn hình Nhập mã xác thực OTP 6 số.
 * Hỗ trợ tự động nhảy ô khi gõ, nút điền nhanh phục vụ demo, và đếm ngược 60 giây.
 */
@AndroidEntryPoint
public class OtpVerificationFragment extends BaseFragment<FragmentOtpVerificationBinding> {

    private String targetEmail = "";
    private String currentOtp = "829314";
    private CountDownTimer countDownTimer;

    @Override
    protected FragmentOtpVerificationBinding inflateViewBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return FragmentOtpVerificationBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        if (getArguments() != null) {
            targetEmail = getArguments().getString(ForgotPasswordFragment.KEY_EMAIL, "");
            currentOtp = getArguments().getString(ForgotPasswordFragment.KEY_OTP, "829314");
        }

        binding.tvOtpSubtitle.setText(String.format("Mã xác thực gồm 6 chữ số đã được gửi tới:\n%s", targetEmail));
        updateDemoOtpBanner();
        setupOtpInputBoxes();
        startCountdownTimer();
    }

    private void updateDemoOtpBanner() {
        binding.tvDemoOtpCode.setText(String.format("Mã OTP thử nghiệm của bạn là: %s", currentOtp));
    }

    private void setupOtpInputBoxes() {
        // Tự động chuyển focus sang ô tiếp theo khi nhập đủ 1 chữ số
        setupBoxWatcher(binding.etOtp1, binding.etOtp2, null);
        setupBoxWatcher(binding.etOtp2, binding.etOtp3, binding.etOtp1);
        setupBoxWatcher(binding.etOtp3, binding.etOtp4, binding.etOtp2);
        setupBoxWatcher(binding.etOtp4, binding.etOtp5, binding.etOtp3);
        setupBoxWatcher(binding.etOtp5, binding.etOtp6, binding.etOtp4);
        setupBoxWatcher(binding.etOtp6, null, binding.etOtp5);

        // Nút điền nhanh mã OTP (Tiện ích chấm điểm đồ án)
        binding.btnQuickFillOtp.setOnClickListener(v -> fillOtp(currentOtp));
    }

    private void setupBoxWatcher(EditText current, EditText next, EditText previous) {
        current.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() == 1 && next != null) {
                    next.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        current.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL) {
                if (current.getText().length() == 0 && previous != null) {
                    previous.requestFocus();
                    previous.setText("");
                    return true;
                }
            }
            return false;
        });
    }

    private void fillOtp(String otp) {
        if (otp != null && otp.length() == 6) {
            binding.etOtp1.setText(String.valueOf(otp.charAt(0)));
            binding.etOtp2.setText(String.valueOf(otp.charAt(1)));
            binding.etOtp3.setText(String.valueOf(otp.charAt(2)));
            binding.etOtp4.setText(String.valueOf(otp.charAt(3)));
            binding.etOtp5.setText(String.valueOf(otp.charAt(4)));
            binding.etOtp6.setText(String.valueOf(otp.charAt(5)));
            binding.etOtp6.requestFocus();
            binding.etOtp6.setSelection(1);
        }
    }

    private void startCountdownTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        binding.tvResendOtp.setEnabled(false);
        binding.tvResendOtp.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_disabled));

        countDownTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (!isAdded()) return;
                long seconds = millisUntilFinished / 1000;
                binding.tvCountdown.setText(String.format(Locale.getDefault(), "00:%02d", seconds));
            }

            @Override
            public void onFinish() {
                if (!isAdded()) return;
                binding.tvCountdown.setText("00:00");
                binding.tvResendOtp.setEnabled(true);
                binding.tvResendOtp.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
            }
        }.start();
    }

    @Override
    protected void initListener() {
        // Nút quay lại
        binding.btnBack.setOnClickListener(v -> popBackStack());

        // Nút gửi lại mã OTP
        binding.tvResendOtp.setOnClickListener(v -> {
            int randomOtp = 100000 + new Random().nextInt(900000);
            currentOtp = String.valueOf(randomOtp);
            updateDemoOtpBanner();
            clearOtpBoxes();
            startCountdownTimer();
            showToast("Đã cấp lại mã OTP mới: " + currentOtp);
        });

        // Nút xác nhận mã OTP
        binding.btnVerifyOtp.setOnClickListener(v -> verifyOtpCode());
    }

    private void clearOtpBoxes() {
        binding.etOtp1.setText("");
        binding.etOtp2.setText("");
        binding.etOtp3.setText("");
        binding.etOtp4.setText("");
        binding.etOtp5.setText("");
        binding.etOtp6.setText("");
        binding.etOtp1.requestFocus();
    }

    private void verifyOtpCode() {
        String enteredOtp = binding.etOtp1.getText().toString().trim()
                + binding.etOtp2.getText().toString().trim()
                + binding.etOtp3.getText().toString().trim()
                + binding.etOtp4.getText().toString().trim()
                + binding.etOtp5.getText().toString().trim()
                + binding.etOtp6.getText().toString().trim();

        if (enteredOtp.length() < 6) {
            showToast("Vui lòng nhập đủ 6 chữ số mã OTP.");
            return;
        }

        if (enteredOtp.equals(currentOtp)) {
            hideKeyboard();
            showToast("Xác thực OTP thành công!");

            // Chuyển sang màn hình Đặt lại mật khẩu mới
            Bundle bundle = new Bundle();
            bundle.putString(ForgotPasswordFragment.KEY_EMAIL, targetEmail);
            navigate(R.id.action_otp_to_reset_password, bundle);
        } else {
            showToast("Mã OTP không chính xác. Vui lòng kiểm tra lại!");
        }
    }

    @Override
    protected void initData() {}

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
