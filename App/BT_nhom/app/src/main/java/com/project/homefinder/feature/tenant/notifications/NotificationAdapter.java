package com.project.homefinder.feature.tenant.notifications;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.project.homefinder.R;
import com.project.homefinder.core.util.NotificationHelper.NotificationItem;
import com.project.homefinder.databinding.ItemNotificationBinding;

import java.util.ArrayList;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotifViewHolder> {

    public interface OnNotificationClickListener {
        void onItemClick(NotificationItem item);
        void onDeleteClick(NotificationItem item);
    }

    private final List<NotificationItem> items = new ArrayList<>();
    private OnNotificationClickListener listener;

    public void setOnNotificationClickListener(OnNotificationClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<NotificationItem> newList) {
        items.clear();
        if (newList != null) {
            items.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotifViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationBinding binding = ItemNotificationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new NotifViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NotifViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class NotifViewHolder extends RecyclerView.ViewHolder {

        private final ItemNotificationBinding binding;

        NotifViewHolder(@NonNull ItemNotificationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(NotificationItem item) {
            Context context = binding.getRoot().getContext();
            binding.tvNotifTitle.setText(item.getTitle());
            binding.tvNotifMessage.setText(item.getMessage());
            binding.tvNotifTime.setText(item.getTime());

            boolean isRead = item.isRead();
            binding.viewUnreadIndicator.setVisibility(isRead ? View.GONE : View.VISIBLE);
            binding.cardNotificationItem.setCardBackgroundColor(
                    ContextCompat.getColor(context, isRead ? R.color.surface_container_lowest : R.color.surface_container_low)
            );
            binding.cardNotificationItem.setStrokeColor(
                    ContextCompat.getColor(context, isRead ? R.color.border : R.color.primary)
            );

            String type = item.getType();
            if ("appointment".equalsIgnoreCase(type)) {
                binding.ivNotifIcon.setImageResource(R.drawable.ic_nav_calendar);
                binding.ivNotifIcon.setColorFilter(ContextCompat.getColor(context, R.color.primary));
            } else if ("favorite".equalsIgnoreCase(type)) {
                binding.ivNotifIcon.setImageResource(R.drawable.ic_heart_filled);
                binding.ivNotifIcon.setColorFilter(ContextCompat.getColor(context, R.color.favorite_red));
            } else if ("rating".equalsIgnoreCase(type)) {
                binding.ivNotifIcon.setImageResource(R.drawable.ic_sparkle);
                binding.ivNotifIcon.setColorFilter(ContextCompat.getColor(context, R.color.secondary));
            } else {
                binding.ivNotifIcon.setImageResource(R.drawable.ic_apartment);
                binding.ivNotifIcon.setColorFilter(ContextCompat.getColor(context, R.color.primary));
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });

            binding.btnDeleteNotif.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(item);
                }
            });
        }
    }
}
