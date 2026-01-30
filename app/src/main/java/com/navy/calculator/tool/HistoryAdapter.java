package com.navy.calculator.tool;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    
    private List<HistoryRecord> historyList;
    private SimpleDateFormat dateFormat;
    
    public HistoryAdapter() {
        dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    }
    
    public void setData(List<HistoryRecord> historyList) {
        this.historyList = historyList;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryRecord record = historyList.get(position);
        holder.bind(record);
    }
    
    @Override
    public int getItemCount() {
        return historyList != null ? historyList.size() : 0;
    }
    
    class ViewHolder extends RecyclerView.ViewHolder {
        
        private TextView tvTime;
        private TextView tvShipName;
        private TextView tvPosition;
        private TextView tvLevel;
        private TextView tvResults;
        
        ViewHolder(View itemView) {
            super(itemView);
            
            tvTime = itemView.findViewById(R.id.tv_time);
            tvShipName = itemView.findViewById(R.id.tv_ship_name);
            tvPosition = itemView.findViewById(R.id.tv_position);
            tvLevel = itemView.findViewById(R.id.tv_level);
            tvResults = itemView.findViewById(R.id.tv_results);
        }
        
        void bind(HistoryRecord record) {
            // 格式化时间
            try {
                Date date = new Date(record.getTimestamp());
                tvTime.setText(dateFormat.format(date));
            } catch (Exception e) {
                tvTime.setText(record.getTimestamp());
            }
            
            tvShipName.setText(record.getShipName());
            tvPosition.setText("位置 " + record.getPosition());
            tvLevel.setText("Lv." + record.getLevel());
            
            // 格式化结果
            String results = record.getResults();
            if (results != null && !results.isEmpty()) {
                String formattedResults = results.replace(";", "\n").replace(":", ": ");
                tvResults.setText(formattedResults);
            } else {
                tvResults.setText("无结果");
            }
            
            // 点击查看详情
            itemView.setOnClickListener(v -> {
                // 可以添加详情对话框
            });
        }
    }
}