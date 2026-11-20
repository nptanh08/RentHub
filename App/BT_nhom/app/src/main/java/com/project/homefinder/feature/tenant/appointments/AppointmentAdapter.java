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
        void onCallClick(Appointment appointment);
        void onLocationClick(Appointment appointment);
        void onDetailClick(Appointment appointment);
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

            // Ảnh phòng
            if (item.getRoomImageUrl() != null && !item.getRoomImageUrl().isEmpty()) {
                Glide.with(context)
                        .load(item.getRoomImageUrl())
                        .transform(new CenterCrop(), new RoundedCorners(24))
                        .placeholder(R.drawable.placeholder_room)
                        .into(binding.ivRoomThumbnail);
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

            // 4. Trạng thái & Giao diện các nút hành động
            String status = item.getStatus() != null ? item.getStatus() : Appointment.STATUS_PENDING;

            if (Appointment.STATUS_PENDING.equalsIgnoreCase(status)) {
                // Chờ xác nhận (Màu vàng amber)
                binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF8E1")));
                binding.ivStatusIcon.setImageResource(R.drawable.ic_schedule);
                binding.ivStatusIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#E65100")));
                binding.tvStatusText.setText("Chờ chủ nhà xác nhận");
                binding.tvStatusText.setTextColor(Color.parseColor("#E65100"));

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

            } else if (Appointment.STATUS_CANCELLED.equalsIgnoreCase(status)) {
                // Đã hủy (Màu đỏ nhạt)
                binding.layoutStatusBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
                binding.ivStatusIcon.setImageResource(R.drawable.ic_close);
                binding.ivStatusIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#C62828")));
                binding.tvStatusText.setText("Đã hủy");
                binding.tvStatusText.setTextColor(Color.parseColor("#C62828"));

                binding.btnActionSecondary.setVisibility(View.GONE);

                binding.btnActionPrimary.setText("Đặt lại lịch hẹn này");
                binding.btnActionPrimary.setIconResource(R.drawable.ic_calendar_today);
                binding.btnActionPrimary.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary)));
                binding.btnActionPrimary.setOnClickListener(v -> {
                    if (listener != null) listener.onRoomClick(item);
                });
            }

            // Click vào thẻ phòng để xem chi tiết phòng
            binding.layoutRoomInfo.setOnClickListener(v -> {
                if (listener != null) listener.onRoomClick(item);
            });
        }
    }
}
