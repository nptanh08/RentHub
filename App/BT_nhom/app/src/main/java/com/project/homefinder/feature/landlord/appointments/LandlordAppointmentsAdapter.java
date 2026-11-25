package com.project.homefinder.feature.landlord.appointments;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.project.homefinder.R;
import com.project.homefinder.core.base.BaseAdapter;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.databinding.ItemLandlordAppointmentBinding;

public class LandlordAppointmentsAdapter extends BaseAdapter<Appointment, ItemLandlordAppointmentBinding> {

    public interface OnAppointmentActionListener {
        void onItemClick(Appointment appointment);
        void onCallTenant(Appointment appointment);
        void onChatTenant(Appointment appointment);
        void onConfirmAppointment(Appointment appointment, View confirmButton);
        void onCompleteAppointment(Appointment appointment);
        void onRentRoomFromAppointment(Appointment appointment);
        void onRejectAppointment(Appointment appointment);
        void onRequestCancelAppointment(Appointment appointment);
        void onApproveCancelRequest(Appointment appointment);
        void onRejectCancelRequest(Appointment appointment);
        void onRoomPreviewClick(Appointment appointment);
    }

    private OnAppointmentActionListener actionListener;

    public void setOnAppointmentActionListener(OnAppointmentActionListener listener) {
        this.actionListener = listener;
    }

    @Override
    protected ItemLandlordAppointmentBinding inflateItemBinding(@NonNull LayoutInflater inflater, @NonNull ViewGroup parent) {
        return ItemLandlordAppointmentBinding.inflate(inflater, parent, false);
    }

    @Override
    protected void bindData(@NonNull ItemLandlordAppointmentBinding binding, Appointment item, int position) {
        Context context = binding.getRoot().getContext();

        // 1. Trạng thái lịch hẹn & Thanh quyết định
        String status = item.getStatus() != null ? item.getStatus() : Appointment.STATUS_PENDING;
        binding.tvCancelReasonBanner.setVisibility(View.GONE);
        binding.btnRejectAppointment.setVisibility(View.VISIBLE);
        binding.btnConfirmAppointment.setVisibility(View.VISIBLE);
        binding.btnRejectAppointment.setEnabled(true);
        binding.btnConfirmAppointment.setEnabled(true);
        binding.btnRejectAppointment.setOnClickListener(null);
        binding.btnConfirmAppointment.setOnClickListener(null);

        if (Appointment.STATUS_CONFIRMED.equalsIgnoreCase(status)) {
            binding.layoutStatusBadge.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_available_bg)));
            binding.ivStatusDot.setImageTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_available)));
            binding.tvStatusBadge.setText(R.string.landlord_apt_status_confirmed);
            binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_available));

            // Hiển thị 2 nút: [Hủy lịch / Quá hạn hủy] + [✓ Đã xem phòng]
            binding.layoutDecisionStrip.setVisibility(View.VISIBLE);
            binding.btnRejectAppointment.setVisibility(View.VISIBLE);
            boolean withinWindow = item.isWithinCancellationWindow(System.currentTimeMillis());
            if (withinWindow) {
                binding.btnRejectAppointment.setText("Hủy lịch");
                binding.btnRejectAppointment.setTextColor(ContextCompat.getColor(context, R.color.favorite_red));
                binding.btnRejectAppointment.setBackgroundTintList(
                        ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
            } else {
                binding.btnRejectAppointment.setText("Quá hạn hủy");
                binding.btnRejectAppointment.setTextColor(ContextCompat.getColor(context, R.color.text_hint));
                binding.btnRejectAppointment.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container)));
            }
            binding.btnRejectAppointment.setOnClickListener(v -> {
                if (actionListener != null) actionListener.onRequestCancelAppointment(item);
            });

            binding.btnConfirmAppointment.setVisibility(View.VISIBLE);
            binding.btnConfirmAppointment.setText("✓ Đã xem phòng");
            binding.btnConfirmAppointment.setTextColor(ContextCompat.getColor(context, R.color.white));
            binding.btnConfirmAppointment.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_available)));
            binding.btnConfirmAppointment.setOnClickListener(v -> {
                if (actionListener != null) actionListener.onCompleteAppointment(item);
            });

        } else if (Appointment.STATUS_COMPLETED.equalsIgnoreCase(status)) {
            binding.layoutStatusBadge.setBackgroundTintList(
                    ColorStateList.valueOf(Color.parseColor("#E3F2FD")));
            binding.ivStatusDot.setImageTintList(
                    ColorStateList.valueOf(Color.parseColor("#1565C0")));
            binding.tvStatusBadge.setText("Đã xem phòng ✓");
            binding.tvStatusBadge.setTextColor(Color.parseColor("#1565C0"));

            binding.tvCancelReasonBanner.setVisibility(View.VISIBLE);
            binding.tvCancelReasonBanner.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E3F2FD")));
            binding.tvCancelReasonBanner.setTextColor(Color.parseColor("#0D47A1"));
            binding.tvCancelReasonBanner.setText("✓ Buổi xem phòng đã hoàn thành. Nếu khách đồng ý thuê, bấm bên dưới để chốt hợp đồng ngay.");

            binding.layoutDecisionStrip.setVisibility(View.VISIBLE);
            binding.btnRejectAppointment.setVisibility(View.GONE);
            binding.btnConfirmAppointment.setVisibility(View.VISIBLE);
            binding.btnConfirmAppointment.setText("🔑 Chốt cho khách thuê phòng");
            binding.btnConfirmAppointment.setTextColor(ContextCompat.getColor(context, R.color.white));
            binding.btnConfirmAppointment.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
            binding.btnConfirmAppointment.setOnClickListener(v -> {
                if (actionListener != null) actionListener.onRentRoomFromAppointment(item);
            });

        } else if (Appointment.STATUS_CANCEL_REQUESTED.equalsIgnoreCase(status)) {
            boolean awaitingLandlordConfirm = item.isAwaitingCancelConfirmationFrom(Appointment.ROLE_LANDLORD);
            String reason = item.getCancelReason();

            binding.layoutStatusBadge.setBackgroundTintList(
                    ColorStateList.valueOf(Color.parseColor("#FFF3E0")));
            binding.ivStatusDot.setImageTintList(
                    ColorStateList.valueOf(Color.parseColor("#E65100")));
            binding.tvStatusBadge.setTextColor(Color.parseColor("#E65100"));

            binding.tvCancelReasonBanner.setVisibility(View.VISIBLE);
            binding.tvCancelReasonBanner.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF3E0")));
            binding.tvCancelReasonBanner.setTextColor(Color.parseColor("#BF360C"));
            binding.layoutDecisionStrip.setVisibility(View.VISIBLE);

            if (!awaitingLandlordConfirm) {
                binding.tvStatusBadge.setText("Chờ khách xác nhận hủy");
                binding.tvCancelReasonBanner.setText("⏳ Bạn đã gửi yêu cầu hủy lịch.\nLý do: "
                        + (reason.isEmpty() ? "Không có" : reason));

                binding.btnRejectAppointment.setVisibility(View.GONE);
                binding.btnConfirmAppointment.setVisibility(View.VISIBLE);
                binding.btnConfirmAppointment.setText("Rút lại yêu cầu hủy");
                binding.btnConfirmAppointment.setTextColor(ContextCompat.getColor(context, R.color.white));
                binding.btnConfirmAppointment.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
                binding.btnConfirmAppointment.setOnClickListener(v -> {
                    if (actionListener != null) actionListener.onRejectCancelRequest(item);
                });
                binding.btnRejectAppointment.setOnClickListener(null);
            } else {
                binding.tvStatusBadge.setText("Khách yêu cầu hủy");
                binding.tvCancelReasonBanner.setText("⚠️ Khách thuê yêu cầu hủy lịch hẹn này.\nLý do: "
                        + (reason.isEmpty() ? "Không có" : reason));

                binding.btnRejectAppointment.setVisibility(View.VISIBLE);
                binding.btnRejectAppointment.setText("Giữ lịch");
                binding.btnRejectAppointment.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
                binding.btnRejectAppointment.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container_high)));
                binding.btnRejectAppointment.setOnClickListener(v -> {
                    if (actionListener != null) actionListener.onRejectCancelRequest(item);
                });

                binding.btnConfirmAppointment.setVisibility(View.VISIBLE);
                binding.btnConfirmAppointment.setText("Đồng ý hủy lịch");
                binding.btnConfirmAppointment.setTextColor(ContextCompat.getColor(context, R.color.white));
                binding.btnConfirmAppointment.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.favorite_red)));
                binding.btnConfirmAppointment.setOnClickListener(v -> {
                    if (actionListener != null) actionListener.onApproveCancelRequest(item);
                });
            }

        } else if (Appointment.STATUS_CANCELLED.equalsIgnoreCase(status)) {
            binding.layoutStatusBadge.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container)));
            binding.ivStatusDot.setImageTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_hint)));
            binding.tvStatusBadge.setText(R.string.landlord_apt_status_cancelled);
            binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.text_hint));

            String reason = item.getCancelReason();
            if (!reason.isEmpty()) {
                binding.tvCancelReasonBanner.setVisibility(View.VISIBLE);
                binding.tvCancelReasonBanner.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
                binding.tvCancelReasonBanner.setTextColor(Color.parseColor("#B71C1C"));
                binding.tvCancelReasonBanner.setText("Lý do hủy: " + reason);
            }

            binding.layoutDecisionStrip.setVisibility(View.GONE);
            binding.btnRejectAppointment.setOnClickListener(null);
            binding.btnConfirmAppointment.setOnClickListener(null);
        } else {
            binding.layoutStatusBadge.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_rejected_bg)));
            binding.ivStatusDot.setImageTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_rejected)));
            binding.tvStatusBadge.setText(R.string.landlord_apt_status_pending);
            binding.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_rejected));

            binding.tvCancelReasonBanner.setVisibility(View.VISIBLE);
            binding.tvCancelReasonBanner.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF8E1")));
            binding.tvCancelReasonBanner.setTextColor(Color.parseColor("#E65100"));
            binding.tvCancelReasonBanner.setText(item.formatPendingAutoCancelHint(System.currentTimeMillis()));

            binding.layoutDecisionStrip.setVisibility(View.VISIBLE);
            binding.btnRejectAppointment.setVisibility(View.VISIBLE);
            binding.btnRejectAppointment.setText(R.string.landlord_apt_btn_reject);
            binding.btnRejectAppointment.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            binding.btnRejectAppointment.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container_high)));

            binding.btnConfirmAppointment.setVisibility(View.VISIBLE);
            binding.btnConfirmAppointment.setText(R.string.landlord_apt_btn_confirm);
            binding.btnConfirmAppointment.setTextColor(ContextCompat.getColor(context, R.color.white));
            binding.btnConfirmAppointment.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));

            binding.btnRejectAppointment.setOnClickListener(v -> {
                if (actionListener != null) actionListener.onRejectAppointment(item);
            });
            binding.btnConfirmAppointment.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onConfirmAppointment(item, binding.btnConfirmAppointment);
                }
            });
        }

        // Mã lịch hẹn & Thời gian gửi
        String bookingCode = item.getBookingCode() != null ? item.getBookingCode() : "#LH-0000";
        String relativeTime = item.getRelativeTimeText() != null ? item.getRelativeTimeText() : "Vừa xong";
        binding.tvBookingCodeAndTime.setText(bookingCode + " • " + relativeTime);

        // 2. Thông tin khách thuê
        String tenantName = item.getTenantName() != null ? item.getTenantName() : "Khách thuê";
        binding.tvTenantName.setText(tenantName);

        String verifiedBadge = item.getTenantVerifiedBadge();
        if (verifiedBadge != null && !verifiedBadge.trim().isEmpty()) {
            binding.tvTenantVerifiedBadge.setVisibility(View.VISIBLE);
            binding.tvTenantVerifiedBadge.setText(verifiedBadge);
        } else {
            binding.tvTenantVerifiedBadge.setVisibility(View.GONE);
        }

        String school = item.getTenantSchool();
        if (school != null && !school.isEmpty()) {
            binding.tvTenantSchool.setVisibility(View.VISIBLE);
            binding.tvTenantSchool.setText(school);
        } else {
            binding.tvTenantSchool.setVisibility(View.GONE);
        }

        String tenantRating = item.getTenantRating();
        if (tenantRating != null && !tenantRating.trim().isEmpty()) {
            binding.tvTenantRating.setVisibility(View.VISIBLE);
            binding.tvTenantRating.setText(tenantRating);
        } else {
            binding.tvTenantRating.setVisibility(View.GONE);
        }

        String extra = item.getTenantGroupSize();
        if (extra != null && !extra.isEmpty()) {
            binding.tvTenantPhoneOrExtra.setText(extra);
        } else {
            String phone = item.getTenantPhone() != null ? item.getTenantPhone() : "";
            if (phone.length() > 7) {
                binding.tvTenantPhoneOrExtra.setText(phone.substring(0, 4) + " " + phone.substring(4, 7) + " •••");
            } else {
                binding.tvTenantPhoneOrExtra.setText(!phone.isEmpty() ? phone : "Chưa có SĐT");
            }
        }

        // 3. Thông tin phòng xem trước
        binding.tvRoomCode.setText(item.getRoomCode() != null && !item.getRoomCode().isEmpty() ? item.getRoomCode() : "Phòng xem");
        binding.tvRoomTitle.setText(item.getRoomTitle() != null ? item.getRoomTitle() : "");
        binding.tvRoomPrice.setText(item.getRoomPriceText() != null ? item.getRoomPriceText() : "");
        binding.tvRoomAvailability.setText(item.getRoomAvailability() != null ? item.getRoomAvailability() : "");

        if (item.getRoomImageUrl() != null && !item.getRoomImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(item.getRoomImageUrl())
                    .transform(new CenterCrop(), new RoundedCorners(16))
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .into(binding.ivRoomThumb);
        } else {
            binding.ivRoomThumb.setImageResource(R.drawable.placeholder_room);
        }

        binding.ivRoomThumb.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onRoomPreviewClick(item);
        });

        // 4. Khung giờ hẹn xem
        String timeDisplay = item.getDateTimeFormatted() != null && !item.getDateTimeFormatted().isEmpty()
                ? item.getDateTimeFormatted()
                : (item.getAppointmentTime() + " - " + item.getAppointmentDate());
        binding.tvAppointmentDateTime.setText(timeDisplay);

        String tag = item.getTimeSlotTag();
        if (tag != null && !tag.isEmpty()) {
            binding.tvTimeSlotTag.setVisibility(View.VISIBLE);
            binding.tvTimeSlotTag.setText(tag);
        } else {
            binding.tvTimeSlotTag.setVisibility(View.GONE);
        }

        String subtext = item.getTimeSlotSubtext();
        if (subtext != null && !subtext.isEmpty()) {
            binding.tvTimeSlotSubtext.setVisibility(View.VISIBLE);
            binding.tvTimeSlotSubtext.setText(subtext);
        } else {
            binding.tvTimeSlotSubtext.setVisibility(View.GONE);
        }

        // 5. Ghi chú của khách
        String note = item.getNote();
        if (note != null && !note.trim().isEmpty()) {
            binding.layoutTenantNote.setVisibility(View.VISIBLE);
            binding.tvTenantNote.setText("\"" + note.trim() + "\"");
        } else {
            binding.layoutTenantNote.setVisibility(View.GONE);
        }

        binding.getRoot().setOnClickListener(v -> {
            if (actionListener != null) actionListener.onItemClick(item);
        });

        // 6. Nút liên hệ nhanh
        String rawPhone = item.getTenantPhone() != null ? item.getTenantPhone() : "0912 345 •••";
        String maskedPhone = rawPhone.length() > 7 ? rawPhone.substring(0, 4) + " " + rawPhone.substring(4, 7) + " •••" : rawPhone;
        binding.btnCallTenant.setText(context.getString(R.string.landlord_apt_btn_call, maskedPhone));

        binding.btnCallTenant.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onCallTenant(item);
        });

        binding.btnChatTenant.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onChatTenant(item);
        });
    }
}
