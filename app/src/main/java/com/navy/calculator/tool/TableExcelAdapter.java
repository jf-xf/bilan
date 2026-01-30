package com.navy.calculator.tool;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

public class TableExcelAdapter extends BaseAdapter {
    
    private Context context;
    private Cursor cursor;
    private String[] columnNames;
    private String tableName;
    
    public TableExcelAdapter(Context context, Cursor cursor, String tableName) {
        this.context = context;
        this.cursor = cursor;
        this.tableName = tableName;
        if (cursor != null) {
            this.columnNames = cursor.getColumnNames();
        }
    }
    
    @Override
    public int getCount() {
        return cursor != null ? cursor.getCount() + 1 : 1; // +1 用于表头
    }
    
    @Override
    public Object getItem(int position) {
        if (position == 0) {
            return columnNames; // 表头
        }
        
        if (cursor != null && cursor.moveToPosition(position - 1)) {
            String[] rowData = new String[columnNames.length];
            for (int i = 0; i < columnNames.length; i++) {
                rowData[i] = cursor.getString(i);
            }
            return rowData;
        }
        
        return null;
    }
    
    @Override
    public long getItemId(int position) {
        return position;
    }
    
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (position == 0) {
            // 表头行
            return createHeaderView(convertView, parent);
        } else {
            // 数据行
            return createDataView(position - 1, convertView, parent);
        }
    }
    
    private View createHeaderView(View convertView, ViewGroup parent) {
        ViewHolder holder;
        
        if (convertView == null || !(convertView.getTag() instanceof ViewHolder)) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_table_row, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        
        // 设置表头数据
        for (int i = 0; i < Math.min(columnNames.length, holder.textViews.length); i++) {
            String columnName = ChineseMapping.getChineseColumnName(tableName, columnNames[i]);
            holder.textViews[i].setText(columnName);
            holder.textViews[i].setTextColor(ContextCompat.getColor(context, R.color.white));
            holder.textViews[i].setBackgroundColor(ContextCompat.getColor(context, R.color.primary_color));
            holder.textViews[i].setTypeface(null, android.graphics.Typeface.BOLD);
        }
        
        return convertView;
    }
    
    private View createDataView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        
        if (convertView == null || !(convertView.getTag() instanceof ViewHolder)) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_table_row, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        
        // 移动到指定位置
        if (cursor != null && cursor.moveToPosition(position)) {
            // 设置数据
            for (int i = 0; i < Math.min(columnNames.length, holder.textViews.length); i++) {
                String value = cursor.getString(i);
                holder.textViews[i].setText(value != null ? value : "");
                
                // 交替行颜色
                if (position % 2 == 0) {
                    holder.textViews[i].setBackgroundColor(ContextCompat.getColor(context, R.color.white));
                } else {
                    holder.textViews[i].setBackgroundColor(ContextCompat.getColor(context, R.color.gray_light));
                }
                
                holder.textViews[i].setTextColor(ContextCompat.getColor(context, R.color.black));
                holder.textViews[i].setTypeface(null, android.graphics.Typeface.NORMAL);
            }
        }
        
        return convertView;
    }
    
    public void updateCursor(Cursor newCursor) {
        if (cursor != null) {
            cursor.close();
        }
        cursor = newCursor;
        if (cursor != null) {
            columnNames = cursor.getColumnNames();
        }
        notifyDataSetChanged();
    }
    
    public void close() {
        if (cursor != null) {
            cursor.close();
        }
    }
    
    static class ViewHolder {
        TextView[] textViews;
        
        ViewHolder(View view) {
            textViews = new TextView[] {
                view.findViewById(R.id.tv_column1),
                view.findViewById(R.id.tv_column2),
                view.findViewById(R.id.tv_column3),
                view.findViewById(R.id.tv_column4),
                view.findViewById(R.id.tv_column5),
                view.findViewById(R.id.tv_column6),
                view.findViewById(R.id.tv_column7),
                view.findViewById(R.id.tv_column8)
            };
        }
    }
}