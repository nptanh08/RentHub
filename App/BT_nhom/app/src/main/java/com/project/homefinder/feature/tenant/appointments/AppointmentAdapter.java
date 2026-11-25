package com.project.homefinder.feature.tenant.appointments;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.Appointment;
import com.project.homefinder.databinding.ItemAppointmentCardBinding;

import java.util.ArrayList;
import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    public interface OnAppointmentActionListener {
        void onRoomClick(Appointment appointment);
        void onCancelClick(Appointment appointment);
        void onRequestCancelClick(Appointment appointment);
        void onApproveCancelRequestClick(Appointment appointment);
        void onRejectCancelRequestClick(Appointment appointment);
        void onCallClick(Appointment appointment);
        void onLocationClick(Appointment appointment);
        void onDetailClick(Appointment appointment);
        void onReviewRoomClick(Appointment appointment);
    }

    private final List<Appointment> list = new ArrayList<>();
    private OnAppointmentActionListener listener;

    public void setOnAppointmentActionListener(OnAppointmentActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<Appointment> newList) {
        list.clear();
        if (newList != null) {
            list.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAppointmentCardBinding binding = ItemAppointmentCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AppointmentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        holder.bind(list.get(position));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class AppointmentViewHolder extends RecyclerView.ViewHolder {

        private final ItemAppointmentCardBinding binding;

        public AppointmentViewHolder(@NonNull ItemAppointmentCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Appointment item) {
            Context context = itemView.getContext();

            // 1. Mã lịch hẹn & Thông tin phòng
            binding.tvBookingCode.setText(item.getBookingCode());
            binding.tvRoomTitle.setText(item.getRoomTitle());
            binding.tvRoomAddress.setText(item.getRoomAddress());

            String priceStr = item.getRoomPriceText();
            if (priceStr != null) {
                priceStr = priceStr.replace("đ/tháng", "").replace("/tháng", "").trim();
            } else {
                priceStr = "";
            }
            binding.tvRoomPrice.setText(priceStr);

            // Ảnh phòng (reset placeholder khi tái sử dụng ViewHolder)
            if (item.getRoomImageUrl() != null && !item.getRoomImageUrl().isEmpty()) {
                Glide.with(context)
                        .load(item.getRoomImageUrl())
                        .transform(new CenterCrop(), new RoundedCorners(24))
                        .placeholder(R.drawable.placeholder_room)
                        .error(R.drawable.placeholder_room)
                        .into(binding.ivRoomThumbnail);
            } else {
                Glide.with(context).clear(binding.ivRoomThumbnail);
                binding.ivRoomThumbnail.setImageResource(R.drawable.placeholder_room);
            }

            // 2. Thời gian xem phòng & Countdown badge
            binding.tvMeetingTime.setText(item.getDateTimeFormatted());
            binding.tvCountdownBadge.setText(item.getCountdownBadge() != null ? item.getCountdownBadge() : "Sắp tới");

            // 3. Thông tin chủ nhà
            binding.tvLandlordInitials.setText(item.getLandlordInitials() != null ? item.getLandlordInitials() : "CH");
            binding.tvLandlordName.setText(item.getLandlordName() != null ? item.getLandlordName() : "Chủ nhà");
            binding.tvLandlordPhone.setText(item.getLandlordPhone() != null && !item.getLandlordPhone().isEmpty() ? item.getLandlordPhone() : "Chưa có SĐT");
            String sub = item.getLandlordSubtitle();
            if (sub != null && !sub.trim().isEmpty()) {
                binding.tvLandlordSubtitle.setVisibility(View.VISIBLE);
                binding.tvLandlordSubtitle.setText(sub);
            } else {
                binding.tvLandlordSubtitle.setVisibility(View.GONE);
            }

            // 4. Trạng thái & Giao diện các nút hành động (reset sạch mọi trạng thái & listener cũ)
            String status = item.getStatus() != null ? item.getStatus() : Appointment.STATUS_PENDING;
            binding.tvCancelReasonBanner.setVisibility(View.GONE);
            binding.btnRequestCancel.setVisibility(View.GONE);
            binding.btnRequestCancel.setOnClickListener(null);
            binding.btnActionSecondary.setOnClickListener(null);
            binding.btnActionPrimary.setOnClickListener(null);

            if (Appointment.STATUS_PENDING.equalsIgnoreCase(status)) {
                // Chờ xác nhận (Màu vàng amber) + hiển thị đếm ngược tự động hủy sau 2 giờ nếu chưa duyệt
                binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF8E1")));
                binding.ivStatusIcon.setImageResource(R.drawable.ic_schedule);
                binding.ivStatusIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#E65100")));
                binding.tvStatusText.setText("Chờ chủ nhà xác nhận");
                binding.tvStatusText.setTextColor(Color.parseColor("#E65100"));

                binding.tvCancelReasonBanner.setVisibility(View.VISIBLE);
                binding.tvCancelReasonBanner.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF8E1")));
                binding.tvCancelReasonBanner.setTextColor(Color.parseColor("#E65100"));
                binding.tvCancelReasonBanner.setText(item.formatPendingAutoCancelHint(System.currentTimeMillis()));

                // Nút 1: Hủy lịch hẹn
                binding.btnActionSecondary.setVisibility(View.VISIBLE);
                binding.btnActionSecondary.setText("Hủy lịch hẹn");
                binding.btnActionSecondary.setTextColor(ContextCompat.getColor(context, R.color.favorite_red));
                binding.btnActionSecondary.setIconResource(R.drawable.ic_close);
                binding.btnActionSecondary.setIconTint(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.favorite_red)));
                binding.btnActionSecondary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container)));
                binding.btnActionSecondary.setOnClickListener(v -> {
                    if (listener != null) listener.onCancelClick(item);
                });

                // Nút 2: Gọi chủ nhà
                binding.btnActionPrimary.setText("Gọi chủ nhà");
                binding.btnActionPrimary.setIconResource(R.drawable.ic_phone_call);
                binding.btnActionPrimary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
                binding.btnActionPrimary.setOnClickListener(v -> {
                    if (listener != null) listener.onCallClick(item);
                });

            } else if (Appointment.STATUS_CONFIRMED.equalsIgnoreCase(status)) {
                // Đã xác nhận (Màu xanh emerald)
                binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E8F5E9")));
                binding.ivStatusIcon.setImageResource(R.drawable.ic_check_circle);
                binding.ivStatusIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
                binding.tvStatusText.setText("Đã xác nhận");
                binding.tvStatusText.setTextColor(Color.parseColor("#2E7D32"));

                // Nút 1: Xem vị trí / Chỉ đường
                binding.btnActionSecondary.setVisibility(View.VISIBLE);
                binding.btnActionSecondary.setText("Xem vị trí");
                binding.btnActionSecondary.setTextColor(ContextCompat.getColor(context, R.color.on_surface));
                binding.btnActionSecondary.setIconResource(R.drawable.ic_location_pin);
                binding.btnActionSecondary.setIconTint(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
                binding.btnActionSecondary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container)));
                binding.btnActionSecondary.setOnClickListener(v -> {
                    if (listener != null) listener.onLocationClick(item);
                });

                // Nút 2: Ghi chú & Chi tiết
                binding.btnActionPrimary.setText("Ghi chú & Chi tiết");
                binding.btnActionPrimary.setIconResource(R.drawable.ic_edit_note);
                binding.btnActionPrimary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
                binding.btnActionPrimary.setOnClickListener(v -> {
                    if (listener != null) listener.onDetailClick(item);
                });

                // Nút 3: Yêu cầu hủy lịch hẹn (kiểm tra thời hạn cho phép >= 2 giờ trước giờ hẹn)
                boolean withinWindow = item.isWithinCancellationWindow(System.currentTimeMillis());
                binding.btnRequestCancel.setVisibility(View.VISIBLE);
                if (withinWindow) {
                    binding.btnRequestCancel.setText("Yêu cầu hủy lịch hẹn");
                    int redColor = ContextCompat.getColor(context, R.color.favorite_red);
                    binding.btnRequestCancel.setTextColor(redColor);
                    binding.btnRequestCancel.setIconTint(ColorStateList.valueOf(redColor));
                    binding.btnRequestCancel.setStrokeColor(ColorStateList.valueOf(redColor));
                } else {
                    binding.btnRequestCancel.setText("Đã quá hạn hủy (trước 2 giờ)");
                    int hintColor = ContextCompat.getColor(context, R.color.text_hint);
                    binding.btnRequestCancel.setTextColor(hintColor);
                    binding.btnRequestCancel.setIconTint(ColorStateList.valueOf(hintColor));
                    binding.btnRequestCancel.setStrokeColor(ColorStateList.valueOf(hintColor));
                }
                binding.btnRequestCancel.setOnClickListener(v -> {
                    if (listener != null) listener.onRequestCancelClick(item);
                });

            } else if (Appointment.STATUS_COMPLETED.equalsIgnoreCase(status)) {
                // Đã hoàn thành xem phòng (Màu xanh dương đậm)
                binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E3F2FD")));
                binding.ivStatusIcon.setImageResource(R.drawable.ic_check_circle);
                binding.ivStatusIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#1565C0")));
                binding.tvStatusText.setText("Đã xem phòng ✓");
                binding.tvStatusText.setTextColor(Color.parseColor("#1565C0"));

                binding.tvCancelReasonBanner.setVisibility(View.VISIBLE);
                binding.tvCancelReasonBanner.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E3F2FD")));
                binding.tvCancelReasonBanner.setTextColor(Color.parseColor("#0D47A1"));
                binding.tvCancelReasonBanner.setText("✓ Bạn đã hoàn thành buổi xem phòng này. Hãy để lại đánh giá thực tế để hỗ trợ cộng đồng sinh viên nhé!");

                // Nút 1: Xem lại phòng
                binding.btnActionSecondary.setVisibility(View.VISIBLE);
                binding.btnActionSecondary.setText("Xem lại phòng");
                binding.btnActionSecondary.setTextColor(ContextCompat.getColor(context, R.color.on_surface));
                binding.btnActionSecondary.setIconResource(R.drawable.ic_edit_note);
                binding.btnActionSecondary.setIconTint(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
                binding.btnActionSecondary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container)));
                binding.btnActionSecondary.setOnClickListener(v -> {
                    if (listener != null) listener.onRoomClick(item);
                });

                // Nút 2: Đánh giá phòng ngay
                binding.btnActionPrimary.setText("★ Đánh giá phòng");
                binding.btnActionPrimary.setIconResource(R.drawable.ic_star);
                binding.btnActionPrimary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.secondary)));
                binding.btnActionPrimary.setOnClickListener(v -> {
                    if (listener != null) listener.onReviewRoomClick(item);
                });

            } else if (Appointment.STATUS_CANCEL_REQUESTED.equalsIgnoreCase(status)) {
                boolean awaitingTenantConfirm = item.isAwaitingCancelConfirmationFrom(Appointment.ROLE_TENANT);
                String reason = item.getCancelReason();

                binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF3E0")));
                binding.ivStatusIcon.setImageResource(R.drawable.ic_schedule);
                binding.ivStatusIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#E65100")));
                binding.tvStatusText.setTextColor(Color.parseColor("#E65100"));

                binding.tvCancelReasonBanner.setVisibility(View.VISIBLE);
                binding.tvCancelReasonBanner.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF3E0")));
                binding.tvCancelReasonBanner.setTextColor(Color.parseColor("#BF360C"));

                if (!awaitingTenantConfirm) {
                    binding.tvStatusText.setText("Chờ chủ nhà xác nhận hủy");
                    binding.tvCancelReasonBanner.setText("⏳ Bạn đã gửi yêu cầu hủy lịch.\nLý do: "
                            + (reason.isEmpty() ? "Không có" : reason));

                    // Nút 1: Rút lại yêu cầu
                    binding.btnActionSecondary.setVisibility(View.VISIBLE);
                    binding.btnActionSecondary.setText("Rút lại yêu cầu");
                    binding.btnActionSecondary.setTextColor(ContextCompat.getColor(context, R.color.primary));
                    binding.btnActionSecondary.setIconResource(R.drawable.ic_check_circle);
                    binding.btnActionSecondary.setIconTint(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
                    binding.btnActionSecondary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container)));
                    binding.btnActionSecondary.setOnClickListener(v -> {
                        if (listener != null) listener.onRejectCancelRequestClick(item);
                    });

                    // Nút 2: Gọi chủ nhà
                    binding.btnActionPrimary.setText("Gọi chủ nhà");
                    binding.btnActionPrimary.setIconResource(R.drawable.ic_phone_call);
                    binding.btnActionPrimary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
                    binding.btnActionPrimary.setOnClickListener(v -> {
                        if (listener != null) listener.onCallClick(item);
                    });
                } else {
                    binding.tvStatusText.setText("Chủ nhà yêu cầu hủy lịch");
                    binding.tvCancelReasonBanner.setText("⚠️ Chủ nhà muốn hủy lịch hẹn này.\nLý do: "
                            + (reason.isEmpty() ? "Không có" : reason));

                    // Nút 1: Từ chối hủy (Giữ lịch)
                    binding.btnActionSecondary.setVisibility(View.VISIBLE);
                    binding.btnActionSecondary.setText("Giữ lịch hẹn");
                    binding.btnActionSecondary.setTextColor(ContextCompat.getColor(context, R.color.on_surface));
                    binding.btnActionSecondary.setIconResource(R.drawable.ic_check_circle);
                    binding.btnActionSecondary.setIconTint(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
                    binding.btnActionSecondary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container)));
                    binding.btnActionSecondary.setOnClickListener(v -> {
                        if (listener != null) listener.onRejectCancelRequestClick(item);
                    });

                    // Nút 2: Đồng ý hủy
                    binding.btnActionPrimary.setText("Đồng ý hủy");
                    binding.btnActionPrimary.setIconResource(R.drawable.ic_close);
                    binding.btnActionPrimary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.favorite_red)));
                    binding.btnActionPrimary.setOnClickListener(v -> {
                        if (listener != null) listener.onApproveCancelRequestClick(item);
                    });
                }

            } else if (Appointment.STATUS_CANCELLED.equalsIgnoreCase(status)) {
                // Đã hủy (Màu đỏ nhạt)
                binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
                binding.ivStatusIcon.setImageResource(R.drawable.ic_close);
                binding.ivStatusIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#C62828")));
                binding.tvStatusText.setText("Đã hủy");
                binding.tvStatusText.setTextColor(Color.parseColor("#C62828"));

                String reason = item.getCancelReason();
                if (!reason.isEmpty()) {
                    binding.tvCancelReasonBanner.setVisibility(View.VISIBLE);
                    binding.tvCancelReasonBanner.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
                    binding.tvCancelReasonBanner.setTextColor(Color.parseColor("#B71C1C"));
                    binding.tvCancelReasonBanner.setText("Lý do hủy: " + reason);
                }

                binding.btnActionSecondary.setVisibility(View.GONE);

                binding.btnActionPrimary.setText("Đặt lại lịch hẹn này");
                binding.btnActionPrimary.setIconResource(R.drawable.ic_calendar_today);
                binding.btnActionPrimary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
                binding.btnActionPrimary.setOnClickListener(v -> {
                    if (listener != null) listener.onRoomClick(item);
                });
            } else {
                // Fallback an toàn cho trạng thái không xác định khi tái sử dụng ViewHolder
                binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_container)));
                binding.ivStatusIcon.setImageResource(R.drawable.ic_schedule);
                binding.ivStatusIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_secondary)));
                binding.tvStatusText.setText("Đang cập nhật");
                binding.tvStatusText.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));

                binding.btnActionSecondary.setVisibility(View.GONE);
                binding.btnActionPrimary.setText("Chi tiết");
                binding.btnActionPrimary.setIconResource(R.drawable.ic_edit_note);
                binding.btnActionPrimary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
                binding.btnActionPrimary.setOnClickListener(v -> {
                    if (listener != null) listener.onDetailClick(item);
                });
            }

            // Click vào thẻ phòng để xem chi tiết phòng
            binding.layoutRoomInfo.setOnClickListener(v -> {
                if (listener != null) listener.onRoomClick(item);
            });
        }
    }
}
