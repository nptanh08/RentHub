package com.project.homefinder.feature.landlord.market;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.project.homefinder.R;
import com.project.homefinder.core.data.model.MarketRoomItem;
import com.project.homefinder.databinding.ItemMarketCompetitorRoomBinding;

import java.util.ArrayList;
import java.util.List;

public class MarketCompetitorRoomsAdapter extends RecyclerView.Adapter<MarketCompetitorRoomsAdapter.ViewHolder> {

    public interface OnMarketRoomActionListener {
        void onRoomClick(MarketRoomItem item);
        void onEditPriceClick(MarketRoomItem item);
    }

    private final List<MarketRoomItem> rooms = new ArrayList<>();
    private OnMarketRoomActionListener actionListener;

    public void setOnMarketRoomActionListener(OnMarketRoomActionListener listener) {
        this.actionListener = listener;
    }

    public void submitList(List<MarketRoomItem> newRooms) {
        rooms.clear();
        if (newRooms != null) {
            rooms.addAll(newRooms);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMarketCompetitorRoomBinding binding = ItemMarketCompetitorRoomBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(rooms.get(position));
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemMarketCompetitorRoomBinding binding;

        ViewHolder(ItemMarketCompetitorRoomBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(MarketRoomItem item) {
            Context context = itemView.getContext();

            // Thumbnail
            Glide.with(context)
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.placeholder_room)
                    .error(R.drawable.placeholder_room)
                    .centerCrop()
                    .into(binding.ivRoomThumb);

            // Street Location
            binding.tvStreetLocation.setText(item.getStreetLocation());

            // Owner Room vs Competitor
            if (item.isLandlordOwnRoom()) {
                binding.llOwnerBanner.setVisibility(View.VISIBLE);
                String code = item.getOwnRoomCode();
                binding.tvOwnerBannerTitle.setText(code != null && !code.trim().isEmpty()
                        ? ("📌 PHÒNG CỦA BẠN ĐANG ĐĂNG (" + code.trim() + ")")
                        : "📌 PHÒNG CỦA BẠN ĐANG ĐĂNG");
                binding.tvComparisonBadge.setVisibility(View.GONE);
                binding.tvBestValueBadge.setVisibility(View.VISIBLE);
                binding.tvBestValueBadge.setText(item.getComparisonBadge());

                binding.btnCardAction.setVisibility(View.VISIBLE);
                binding.btnCardAction.setText(context.getString(R.string.landlord_market_card_edit_price));
                binding.tvCompetitorMetric.setVisibility(View.GONE);
            } else {
                binding.llOwnerBanner.setVisibility(View.GONE);
                binding.tvBestValueBadge.setVisibility(View.GONE);
                binding.tvComparisonBadge.setVisibility(View.VISIBLE);
                binding.tvComparisonBadge.setText(item.getComparisonBadge());

                // Set badge style based on comparison type
                if (item.getComparisonType() == MarketRoomItem.TYPE_CHEAPER) {
                    binding.tvComparisonBadge.setBackgroundResource(R.drawable.bg_badge_cheaper);
                    binding.tvComparisonBadge.setTextColor(ContextCompat.getColor(context, R.color.primary));
                } else if (item.getComparisonType() == MarketRoomItem.TYPE_RIVAL) {
                    binding.tvComparisonBadge.setBackgroundResource(R.drawable.bg_badge_rival);
                    binding.tvComparisonBadge.setTextColor(ContextCompat.getColor(context, R.color.status_rejected));
                } else {
                    binding.tvComparisonBadge.setBackgroundResource(R.drawable.bg_badge_higher);
                    binding.tvComparisonBadge.setTextColor(ContextCompat.getColor(context, R.color.status_rejected));
                }

                binding.btnCardAction.setVisibility(View.GONE);
                binding.tvCompetitorMetric.setVisibility(View.VISIBLE);
                binding.tvCompetitorMetric.setText(item.getActionOrMetric());
            }

            // Room Title & Price
            binding.tvRoomTitle.setText(item.getTitle());
            binding.tvRoomPrice.setText(item.getFormattedPrice());

            // Distance & Area
            binding.tvDistanceAndArea.setText(String.format("%s • %s", item.getDistanceToCampus(), item.getArea()));

            // Amenities Chips
            binding.llAmenitiesChipGroup.removeAllViews();
            if (item.getAmenities() != null && !item.getAmenities().isEmpty()) {
                for (String amenity : item.getAmenities()) {
                    TextView chipView = new TextView(context);
                    chipView.setText(amenity);
                    chipView.setTextSize(11f);
                    chipView.setTextColor(ContextCompat.getColor(context, R.color.on_surface_variant));
                    chipView.setBackgroundResource(R.drawable.bg_pill_search_tag);
                    chipView.setPadding(dpToPx(context, 8), dpToPx(context, 3), dpToPx(context, 8), dpToPx(context, 3));

                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    lp.setMarginEnd(dpToPx(context, 6));
                    chipView.setLayoutParams(lp);

                    binding.llAmenitiesChipGroup.addView(chipView);
                }
            }

            // Social Proof / Performance
            binding.tvSocialProof.setText(item.getSocialProof());

            // Click Listeners
            itemView.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onRoomClick(item);
                }
            });

            binding.btnCardAction.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onEditPriceClick(item);
                }
            });
        }

        private int dpToPx(Context context, int dp) {
            float density = context.getResources().getDisplayMetrics().density;
            return Math.round(dp * density);
        }
    }
}
