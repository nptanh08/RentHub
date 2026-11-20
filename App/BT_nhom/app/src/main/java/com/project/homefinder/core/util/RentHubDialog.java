package com.project.homefinder.core.util;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.project.homefinder.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Hệ thống Hộp thoại hiện đại chuẩn Material 3 dành riêng cho RentHub.
 * Thay thế hoàn toàn AlertDialog mặc định bằng thẻ trắng bo góc 24dp,
 * Icon Header tròn, Khung thông tin chi tiết (Info Card), Danh sách tùy chọn dạng thẻ
 * và hệ thống nút bấm Pill Button đồng bộ thương hiệu.
 */
public class RentHubDialog {

    public static final int THEME_PRIMARY = 0;
    public static final int THEME_SUCCESS = 1;
    public static final int THEME_WARNING = 2;
    public static final int THEME_DANGER = 3;
    public static final int THEME_GOLD = 4;

    public interface OnActionClickListener {
        void onClick(Dialog dialog);
    }

    public interface OnItemSelectListener {
        void onSelect(Dialog dialog, int index);
    }

    private static class InfoRow {
        final String label;
        final String value;
        final boolean highlightValue;

        InfoRow(String label, String value, boolean highlightValue) {
            this.label = label;
            this.value = value;
            this.highlightValue = highlightValue;
        }
    }

    private static class OptionItem {
        final String title;
        final String subtitle;

        OptionItem(String title, String subtitle) {
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    /**
     * Rút gọn mã Firebase ID dài (VD: HfIPDFG2ZsuVntb6kljG) thành mã chuyên nghiệp (#RH-6KLJG)
     */
    public static String formatShortCode(@Nullable String rawCode) {
        if (rawCode == null || rawCode.trim().isEmpty()) {
            return "#RH-8410";
        }
        String clean = rawCode.trim();
        if (clean.startsWith("#RH-") || clean.startsWith("RH-") || clean.startsWith("HĐ-")) {
            return clean.startsWith("#") ? clean : "#" + clean;
        }
        if (clean.length() > 8) {
            String suffix = clean.substring(clean.length() - 5).toUpperCase();
            return "#RH-" + suffix;
        }
        return "#" + clean.toUpperCase();
    }

    public static Builder builder(@NonNull Context context) {
        return new Builder(context);
    }

    public static void show(@NonNull Context context, @NonNull String title, @Nullable String message) {
        builder(context)
                .setTitle(title)
                .setSubtitle(message)
                .setPrimaryButton(context.getString(R.string.btn_agree), null)
                .show();
    }

    /**
     * Hiển thị hộp thoại thông báo mất kết nối mạng chuẩn RentHub
     */
    public static void showNoInternet(@NonNull Context context, @Nullable Runnable onRetry) {
        Builder builder = builder(context)
                .setTheme(THEME_WARNING)
                .setIcon("📶")
                .setTitle(context.getString(R.string.network_offline_dialog_title))
                .setSubtitle(context.getString(R.string.network_offline_dialog_message));

        if (onRetry != null) {
            builder.setPrimaryButton(context.getString(R.string.network_retry), dialog -> onRetry.run())
                    .setSecondaryButton("Đóng", Dialog::dismiss);
        } else {
            builder.setPrimaryButton(context.getString(R.string.btn_agree), null);
        }
        builder.show();
    }

    public static class Builder {
        private final Context context;
        private int theme = THEME_PRIMARY;
        private String iconEmoji = "✨";
        private String title;
        private String subtitle;
        private String noticeBannerText;
        private final List<InfoRow> infoRows = new ArrayList<>();
        private final List<OptionItem> optionItems = new ArrayList<>();
        private int selectedOptionIndex = -1;
        private OnItemSelectListener optionSelectListener;
        private View customView;

        private String primaryText;
        private OnActionClickListener primaryListener;
        private boolean autoDismissPrimary = true;
        private boolean primaryIsDanger = false;

        private String secondaryText;
        private OnActionClickListener secondaryListener;

        private String neutralText;
        private OnActionClickListener neutralListener;

        private boolean stackedButtons = false;
        private boolean cancelable = true;

        public Builder(@NonNull Context context) {
            this.context = context;
        }

        public Builder setTheme(int theme) {
            this.theme = theme;
            if (theme == THEME_DANGER) {
                this.primaryIsDanger = true;
            }
            return this;
        }

        public Builder setIcon(@NonNull String emoji) {
            this.iconEmoji = emoji;
            return this;
        }

        public Builder setTitle(@NonNull String title) {
            this.title = title;
            return this;
        }

        public Builder setSubtitle(@Nullable String subtitle) {
            this.subtitle = subtitle;
            return this;
        }

        public Builder addInfoRow(@NonNull String label, @Nullable String value) {
            return addInfoRow(label, value, false);
        }

        public Builder addInfoRow(@NonNull String label, @Nullable String value, boolean highlightValue) {
            this.infoRows.add(new InfoRow(label, value != null ? value : "—", highlightValue));
            return this;
        }

        public Builder setNoticeBanner(@Nullable String noticeText) {
            this.noticeBannerText = noticeText;
            return this;
        }

        public Builder setCustomView(@Nullable View view) {
            this.customView = view;
            return this;
        }

        public Builder setOptions(@NonNull String[] items, int selectedIndex, @NonNull OnItemSelectListener listener) {
            this.optionItems.clear();
            for (String raw : items) {
                if (raw != null && raw.contains("\n")) {
                    String[] parts = raw.split("\n", 2);
                    this.optionItems.add(new OptionItem(parts[0], parts[1]));
                } else {
                    this.optionItems.add(new OptionItem(raw != null ? raw : "", null));
                }
            }
            this.selectedOptionIndex = selectedIndex;
            this.optionSelectListener = listener;
            return this;
        }

        public Builder setPrimaryButton(@NonNull String text, @Nullable OnActionClickListener listener) {
            this.primaryText = text;
            this.primaryListener = listener;
            return this;
        }

        public Builder setAutoDismissPrimary(boolean autoDismiss) {
            this.autoDismissPrimary = autoDismiss;
            return this;
        }

        public Builder setPrimaryDanger(boolean isDanger) {
            this.primaryIsDanger = isDanger;
            return this;
        }

        public Builder setSecondaryButton(@NonNull String text, @Nullable OnActionClickListener listener) {
            this.secondaryText = text;
            this.secondaryListener = listener;
            return this;
        }

        public Builder setNeutralButton(@NonNull String text, @Nullable OnActionClickListener listener) {
            this.neutralText = text;
            this.neutralListener = listener;
            return this;
        }

        public Builder setStackedButtons(boolean stacked) {
            this.stackedButtons = stacked;
            return this;
        }

        public Builder setCancelable(boolean cancelable) {
            this.cancelable = cancelable;
            return this;
        }

        public Dialog create() {
            Dialog dialog = new Dialog(context);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(cancelable);
            dialog.setCanceledOnTouchOutside(cancelable);

            float density = context.getResources().getDisplayMetrics().density;

            // Root Card Container
            LinearLayout rootCard = new LinearLayout(context);
            rootCard.setOrientation(LinearLayout.VERTICAL);
            rootCard.setGravity(Gravity.CENTER_HORIZONTAL);
            rootCard.setBackgroundResource(R.drawable.bg_dialog_card);
            int padH = dp(22, density);
            int padTop = dp(24, density);
            int padBottom = dp(20, density);
            rootCard.setPadding(padH, padTop, padH, padBottom);

            // 1. Top Circular Icon Badge
            if (iconEmoji != null && !iconEmoji.isEmpty()) {
                TextView tvIconBadge = new TextView(context);
                tvIconBadge.setText(iconEmoji);
                tvIconBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
                tvIconBadge.setGravity(Gravity.CENTER);

                GradientDrawable badgeBg = new GradientDrawable();
                badgeBg.setShape(GradientDrawable.OVAL);
                badgeBg.setColor(getBadgeBackgroundColor());
                badgeBg.setStroke(dp(1, density), getBadgeStrokeColor());
                tvIconBadge.setBackground(badgeBg);

                LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(56, density), dp(56, density));
                iconLp.bottomMargin = dp(14, density);
                tvIconBadge.setLayoutParams(iconLp);
                rootCard.addView(tvIconBadge);
            }

            // 2. Title
            if (title != null && !title.isEmpty()) {
                TextView tvTitle = new TextView(context);
                tvTitle.setText(title);
                tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                tvTitle.setTypeface(null, Typeface.BOLD);
                tvTitle.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
                tvTitle.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                titleLp.bottomMargin = dp(6, density);
                tvTitle.setLayoutParams(titleLp);
                rootCard.addView(tvTitle);
            }

            // 3. Scrollable Body Container (Subtitle + InfoRows + Options + CustomView + NoticeBanner)
            final int maxScrollHeight = (int) (context.getResources().getDisplayMetrics().heightPixels * 0.58f);
            ScrollView scrollView = new ScrollView(context) {
                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    int cappedHeightSpec = MeasureSpec.makeMeasureSpec(maxScrollHeight, MeasureSpec.AT_MOST);
                    super.onMeasure(widthMeasureSpec, cappedHeightSpec);
                }
            };
            scrollView.setFillViewport(false);
            scrollView.setVerticalScrollBarEnabled(false);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            scrollView.setLayoutParams(scrollLp);

            LinearLayout bodyContainer = new LinearLayout(context);
            bodyContainer.setOrientation(LinearLayout.VERTICAL);
            bodyContainer.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            // 3a. Subtitle / Description
            if (subtitle != null && !subtitle.isEmpty()) {
                TextView tvSub = new TextView(context);
                tvSub.setText(subtitle);
                tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                tvSub.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
                tvSub.setLineSpacing(0f, 1.28f);
                tvSub.setGravity(infoRows.isEmpty() && optionItems.isEmpty() && customView == null && subtitle.length() > 140
                        ? Gravity.START : Gravity.CENTER);
                LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                subLp.bottomMargin = dp(12, density);
                tvSub.setLayoutParams(subLp);
                bodyContainer.addView(tvSub);
            }

            // 3b. Structured Info Summary Card
            if (!infoRows.isEmpty()) {
                LinearLayout infoBox = new LinearLayout(context);
                infoBox.setOrientation(LinearLayout.VERTICAL);
                GradientDrawable infoBg = new GradientDrawable();
                infoBg.setShape(GradientDrawable.RECTANGLE);
                infoBg.setCornerRadius(dp(14, density));
                infoBg.setColor(ContextCompat.getColor(context, R.color.surface_container_low));
                infoBg.setStroke(dp(1, density), ContextCompat.getColor(context, R.color.border));
                infoBox.setBackground(infoBg);
                int boxPadH = dp(14, density);
                int boxPadV = dp(12, density);
                infoBox.setPadding(boxPadH, boxPadV, boxPadH, boxPadV);

                LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                boxLp.bottomMargin = dp(12, density);
                infoBox.setLayoutParams(boxLp);

                for (int i = 0; i < infoRows.size(); i++) {
                    InfoRow row = infoRows.get(i);
                    LinearLayout rowLayout = new LinearLayout(context);
                    rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                    rowLayout.setGravity(Gravity.TOP);

                    TextView tvLabel = new TextView(context);
                    tvLabel.setText(row.label);
                    tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    tvLabel.setTextColor(ContextCompat.getColor(context, R.color.text_hint));
                    LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.40f
                    );
                    tvLabel.setLayoutParams(labelLp);

                    TextView tvValue = new TextView(context);
                    tvValue.setText(row.value);
                    tvValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                    tvValue.setTypeface(null, Typeface.BOLD);
                    tvValue.setTextColor(row.highlightValue
                            ? ContextCompat.getColor(context, R.color.primary)
                            : ContextCompat.getColor(context, R.color.text_primary));
                    tvValue.setGravity(Gravity.END);
                    LinearLayout.LayoutParams valLp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.60f
                    );
                    valLp.leftMargin = dp(8, density);
                    tvValue.setLayoutParams(valLp);

                    rowLayout.addView(tvLabel);
                    rowLayout.addView(tvValue);
                    infoBox.addView(rowLayout);

                    if (i < infoRows.size() - 1) {
                        View divider = new View(context);
                        divider.setBackgroundColor(ContextCompat.getColor(context, R.color.divider));
                        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, dp(1, density)
                        );
                        divLp.topMargin = dp(8, density);
                        divLp.bottomMargin = dp(8, density);
                        divider.setLayoutParams(divLp);
                        infoBox.addView(divider);
                    }
                }
                bodyContainer.addView(infoBox);
            }

            // 3c. Selectable Option Cards
            if (!optionItems.isEmpty()) {
                LinearLayout optionsContainer = new LinearLayout(context);
                optionsContainer.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams optContainerLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                optContainerLp.bottomMargin = dp(8, density);
                optionsContainer.setLayoutParams(optContainerLp);

                for (int i = 0; i < optionItems.size(); i++) {
                    final int idx = i;
                    OptionItem item = optionItems.get(i);
                    boolean isSelected = (i == selectedOptionIndex);

                    LinearLayout itemCard = new LinearLayout(context);
                    itemCard.setOrientation(LinearLayout.HORIZONTAL);
                    itemCard.setGravity(Gravity.CENTER_VERTICAL);
                    int itemPadH = dp(14, density);
                    int itemPadV = dp(12, density);
                    itemCard.setPadding(itemPadH, itemPadV, itemPadH, itemPadV);

                    GradientDrawable itemBg = new GradientDrawable();
                    itemBg.setShape(GradientDrawable.RECTANGLE);
                    itemBg.setCornerRadius(dp(12, density));
                    if (isSelected) {
                        itemBg.setColor(ContextCompat.getColor(context, R.color.primary_light));
                        itemBg.setStroke(dp(1.5f, density), ContextCompat.getColor(context, R.color.primary));
                    } else {
                        itemBg.setColor(ContextCompat.getColor(context, R.color.surface_container_low));
                        itemBg.setStroke(dp(1, density), ContextCompat.getColor(context, R.color.border));
                    }
                    itemCard.setBackground(itemBg);

                    LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    if (i < optionItems.size() - 1) {
                        itemLp.bottomMargin = dp(8, density);
                    }
                    itemCard.setLayoutParams(itemLp);

                    LinearLayout textCol = new LinearLayout(context);
                    textCol.setOrientation(LinearLayout.VERTICAL);
                    textCol.setLayoutParams(new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    ));

                    TextView tvOptTitle = new TextView(context);
                    tvOptTitle.setText(item.title);
                    tvOptTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                    tvOptTitle.setTypeface(null, Typeface.BOLD);
                    tvOptTitle.setTextColor(isSelected
                            ? ContextCompat.getColor(context, R.color.primary)
                            : ContextCompat.getColor(context, R.color.text_primary));
                    textCol.addView(tvOptTitle);

                    if (item.subtitle != null && !item.subtitle.isEmpty()) {
                        TextView tvOptSub = new TextView(context);
                        tvOptSub.setText(item.subtitle);
                        tvOptSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                        tvOptSub.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
                        LinearLayout.LayoutParams subOptLp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        );
                        subOptLp.topMargin = dp(2, density);
                        tvOptSub.setLayoutParams(subOptLp);
                        textCol.addView(tvOptSub);
                    }

                    TextView tvIndicator = new TextView(context);
                    if (selectedOptionIndex >= 0) {
                        tvIndicator.setText(isSelected ? "✓" : "");
                        tvIndicator.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                        tvIndicator.setTypeface(null, Typeface.BOLD);
                        tvIndicator.setTextColor(ContextCompat.getColor(context, R.color.primary));
                    } else {
                        tvIndicator.setText("›");
                        tvIndicator.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
                        tvIndicator.setTypeface(null, Typeface.BOLD);
                        tvIndicator.setTextColor(ContextCompat.getColor(context, R.color.text_hint));
                    }
                    LinearLayout.LayoutParams indLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    indLp.leftMargin = dp(10, density);
                    tvIndicator.setLayoutParams(indLp);

                    itemCard.addView(textCol);
                    itemCard.addView(tvIndicator);

                    itemCard.setOnClickListener(v -> {
                        if (optionSelectListener != null) {
                            optionSelectListener.onSelect(dialog, idx);
                        }
                    });

                    optionsContainer.addView(itemCard);
                }
                bodyContainer.addView(optionsContainer);
            }

            // 3d. Custom View Slot (Forms, RatingBar, Password Inputs)
            if (customView != null) {
                if (customView.getParent() instanceof ViewGroup) {
                    ((ViewGroup) customView.getParent()).removeView(customView);
                }
                LinearLayout.LayoutParams customLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                customLp.bottomMargin = dp(12, density);
                customView.setLayoutParams(customLp);
                bodyContainer.addView(customView);
            }

            // 3e. Notice Banner
            if (noticeBannerText != null && !noticeBannerText.isEmpty()) {
                TextView tvBanner = new TextView(context);
                tvBanner.setText(noticeBannerText);
                tvBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                tvBanner.setTextColor(getNoticeTextColor());
                tvBanner.setLineSpacing(0f, 1.2f);
                int bPadH = dp(12, density);
                int bPadV = dp(10, density);
                tvBanner.setPadding(bPadH, bPadV, bPadH, bPadV);

                GradientDrawable bannerBg = new GradientDrawable();
                bannerBg.setShape(GradientDrawable.RECTANGLE);
                bannerBg.setCornerRadius(dp(12, density));
                bannerBg.setColor(getNoticeBackgroundColor());
                tvBanner.setBackground(bannerBg);

                LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                bannerLp.bottomMargin = dp(12, density);
                tvBanner.setLayoutParams(bannerLp);
                bodyContainer.addView(tvBanner);
            }

            scrollView.addView(bodyContainer);
            rootCard.addView(scrollView);

            // 4. Action Buttons Area
            boolean hasPrimary = !TextUtils.isEmpty(primaryText);
            boolean hasSecondary = !TextUtils.isEmpty(secondaryText);
            boolean hasNeutral = !TextUtils.isEmpty(neutralText);

            if (hasPrimary || hasSecondary || hasNeutral) {
                boolean useVerticalStack = stackedButtons
                        || hasNeutral
                        || (hasPrimary && hasSecondary && (primaryText.length() > 14 || secondaryText.length() > 14));

                LinearLayout btnContainer = new LinearLayout(context);
                btnContainer.setOrientation(useVerticalStack ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams btnContainerLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                btnContainerLp.topMargin = dp(6, density);
                btnContainer.setLayoutParams(btnContainerLp);

                if (useVerticalStack) {
                    // Stacked order: Primary on top, Neutral in middle, Secondary at bottom
                    if (hasPrimary) {
                        TextView btnPrimary = createPillButton(
                                primaryText,
                                primaryIsDanger ? ContextCompat.getColor(context, R.color.status_rejected) : ContextCompat.getColor(context, R.color.primary),
                                Color.WHITE,
                                density
                        );
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, dp(46, density)
                        );
                        if (hasNeutral || hasSecondary) lp.bottomMargin = dp(8, density);
                        btnPrimary.setLayoutParams(lp);
                        btnPrimary.setOnClickListener(v -> {
                            if (primaryListener != null) {
                                primaryListener.onClick(dialog);
                            }
                            if (autoDismissPrimary && dialog.isShowing()) {
                                dialog.dismiss();
                            }
                        });
                        btnContainer.addView(btnPrimary);
                    }

                    if (hasNeutral) {
                        TextView btnNeutral = createPillButton(
                                neutralText,
                                ContextCompat.getColor(context, R.color.primary_light),
                                ContextCompat.getColor(context, R.color.primary),
                                density
                        );
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, dp(44, density)
                        );
                        if (hasSecondary) lp.bottomMargin = dp(8, density);
                        btnNeutral.setLayoutParams(lp);
                        btnNeutral.setOnClickListener(v -> {
                            if (neutralListener != null) {
                                neutralListener.onClick(dialog);
                            }
                            if (dialog.isShowing()) {
                                dialog.dismiss();
                            }
                        });
                        btnContainer.addView(btnNeutral);
                    }

                    if (hasSecondary) {
                        TextView btnSecondary = createPillButton(
                                secondaryText,
                                ContextCompat.getColor(context, R.color.surface_container_high),
                                ContextCompat.getColor(context, R.color.text_primary),
                                density
                        );
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, dp(44, density)
                        );
                        btnSecondary.setLayoutParams(lp);
                        btnSecondary.setOnClickListener(v -> {
                            if (secondaryListener != null) {
                                secondaryListener.onClick(dialog);
                            }
                            if (dialog.isShowing()) {
                                dialog.dismiss();
                            }
                        });
                        btnContainer.addView(btnSecondary);
                    }
                } else {
                    // Side-by-side order: Secondary on left, Primary on right
                    if (hasSecondary) {
                        TextView btnSecondary = createPillButton(
                                secondaryText,
                                ContextCompat.getColor(context, R.color.surface_container_high),
                                ContextCompat.getColor(context, R.color.text_primary),
                                density
                        );
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                0, dp(46, density), 1f
                        );
                        if (hasPrimary) lp.rightMargin = dp(10, density);
                        btnSecondary.setLayoutParams(lp);
                        btnSecondary.setOnClickListener(v -> {
                            if (secondaryListener != null) {
                                secondaryListener.onClick(dialog);
                            }
                            if (dialog.isShowing()) {
                                dialog.dismiss();
                            }
                        });
                        btnContainer.addView(btnSecondary);
                    }

                    if (hasPrimary) {
                        TextView btnPrimary = createPillButton(
                                primaryText,
                                primaryIsDanger ? ContextCompat.getColor(context, R.color.status_rejected) : ContextCompat.getColor(context, R.color.primary),
                                Color.WHITE,
                                density
                        );
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                0, dp(46, density), 1f
                        );
                        btnPrimary.setLayoutParams(lp);
                        btnPrimary.setOnClickListener(v -> {
                            if (primaryListener != null) {
                                primaryListener.onClick(dialog);
                            }
                            if (autoDismissPrimary && dialog.isShowing()) {
                                dialog.dismiss();
                            }
                        });
                        btnContainer.addView(btnPrimary);
                    }
                }

                rootCard.addView(btnContainer);
            }

            dialog.setContentView(rootCard);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                DisplayMetrics dm = context.getResources().getDisplayMetrics();
                int width = (int) (dm.widthPixels * 0.90f);
                window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }

            return dialog;
        }

        public Dialog show() {
            Dialog d = create();
            d.show();
            return d;
        }

        private TextView createPillButton(String text, int bgColor, int textColor, float density) {
            TextView btn = new TextView(context);
            btn.setText(text);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            btn.setTypeface(null, Typeface.BOLD);
            btn.setTextColor(textColor);
            btn.setGravity(Gravity.CENTER);

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(dp(14, density));
            bg.setColor(bgColor);
            btn.setBackground(bg);
            return btn;
        }

        private int getBadgeBackgroundColor() {
            switch (theme) {
                case THEME_SUCCESS:
                    return ContextCompat.getColor(context, R.color.status_available_bg);
                case THEME_WARNING:
                case THEME_DANGER:
                    return ContextCompat.getColor(context, R.color.status_rejected_bg);
                case THEME_GOLD:
                    return ContextCompat.getColor(context, R.color.status_pending_bg);
                default:
                    return ContextCompat.getColor(context, R.color.primary_light);
            }
        }

        private int getBadgeStrokeColor() {
            switch (theme) {
                case THEME_SUCCESS:
                    return ContextCompat.getColor(context, R.color.status_available);
                case THEME_WARNING:
                case THEME_DANGER:
                    return ContextCompat.getColor(context, R.color.status_rejected);
                case THEME_GOLD:
                    return ContextCompat.getColor(context, R.color.secondary);
                default:
                    return ContextCompat.getColor(context, R.color.primary);
            }
        }

        private int getNoticeBackgroundColor() {
            switch (theme) {
                case THEME_SUCCESS:
                    return ContextCompat.getColor(context, R.color.status_available_bg);
                case THEME_WARNING:
                case THEME_DANGER:
                    return ContextCompat.getColor(context, R.color.status_rejected_bg);
                default:
                    return ContextCompat.getColor(context, R.color.primary_light);
            }
        }

        private int getNoticeTextColor() {
            switch (theme) {
                case THEME_SUCCESS:
                    return ContextCompat.getColor(context, R.color.status_available);
                case THEME_WARNING:
                case THEME_DANGER:
                    return ContextCompat.getColor(context, R.color.status_rejected);
                default:
                    return ContextCompat.getColor(context, R.color.primary);
            }
        }

        private int dp(float dpVal, float density) {
            return Math.round(dpVal * density);
        }
    }
}
