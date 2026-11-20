package com.project.homefinder.core.base;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * BaseAdapter chuẩn dùng chung cho toàn bộ danh sách RecyclerView trong ứng dụng.
 * Tích hợp ViewBinding tự động, quản lý dữ liệu (setData, addData, removeItem) và sự kiện click.
 *
 * @param <T> Kiểu dữ liệu phần tử (ví dụ: Room, User, Appointment, Review)
 * @param <VB> Kiểu ViewBinding của item layout
 */
public abstract class BaseAdapter<T, VB extends ViewBinding>
        extends RecyclerView.Adapter<BaseAdapter.BaseViewHolder<VB>> {

    protected List<T> dataList = new ArrayList<>();
    protected OnItemClickListener<T> onItemClickListener;

    public interface OnItemClickListener<T> {
        void onItemClick(T item, int position);
    }

    public void setOnItemClickListener(OnItemClickListener<T> listener) {
        this.onItemClickListener = listener;
    }

    /**
     * Khởi tạo ViewBinding cho từng Item
     */
    protected abstract VB inflateItemBinding(@NonNull LayoutInflater inflater, @NonNull ViewGroup parent);

    /**
     * Đổ dữ liệu vào ViewBinding của từng Item
     */
    protected abstract void bindData(@NonNull VB binding, T item, int position);

    @NonNull
    @Override
    public BaseViewHolder<VB> onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        VB binding = inflateItemBinding(inflater, parent);
        return new BaseViewHolder<>(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BaseViewHolder<VB> holder, int position) {
        T item = dataList.get(position);
        bindData(holder.binding, item, position);

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (onItemClickListener != null && pos != RecyclerView.NO_POSITION) {
                onItemClickListener.onItemClick(item, pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dataList != null ? dataList.size() : 0;
    }

    public void setData(List<T> newData) {
        this.dataList.clear();
        if (newData != null) {
            this.dataList.addAll(newData);
        }
        notifyDataSetChanged();
    }

    public void addData(List<T> moreData) {
        if (moreData != null && !moreData.isEmpty()) {
            int start = this.dataList.size();
            this.dataList.addAll(moreData);
            notifyItemRangeInserted(start, moreData.size());
        }
    }

    public void addItem(T item) {
        if (item != null) {
            this.dataList.add(item);
            notifyItemInserted(this.dataList.size() - 1);
        }
    }

    public void removeItem(int position) {
        if (position >= 0 && position < this.dataList.size()) {
            this.dataList.remove(position);
            notifyItemRemoved(position);
        }
    }

    public T getItem(int position) {
        if (position >= 0 && position < this.dataList.size()) {
            return this.dataList.get(position);
        }
        return null;
    }

    public List<T> getDataList() {
        return dataList;
    }

    public static class BaseViewHolder<VB extends ViewBinding> extends RecyclerView.ViewHolder {
        public final VB binding;

        public BaseViewHolder(@NonNull VB binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
