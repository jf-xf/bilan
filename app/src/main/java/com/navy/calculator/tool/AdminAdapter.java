package com.navy.calculator.tool;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AdminAdapter extends RecyclerView.Adapter<AdminAdapter.AdminViewHolder> {
    private List<ContentValues> dataList;
    private String tableName;

    public AdminAdapter(List<ContentValues> dataList, String tableName) {
        this.dataList = dataList;
        this.tableName = tableName;
    }

    @Override
    public AdminViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin, parent, false);
        return new AdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(AdminViewHolder holder, int position) {
        holder.bind(dataList.get(position), position);
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public void addItem(ContentValues newItem) {
        dataList.add(newItem);
        notifyItemInserted(dataList.size() - 1);
    }

    public boolean saveAllChanges(DatabaseHelper databaseHelper) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        try {
            db.beginTransaction();

            // 清空当前表
            String table = getTableName();
            db.delete(table, null, null);

            // 重新插入所有数据
            for (ContentValues values : dataList) {
                // 移除id，让数据库自动生成
                values.remove("id");
                db.insert(table, null, values);
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction();
        }
    }

    private String getTableName() {
        switch (tableName) {
            case "船": return DatabaseHelper.TABLE_SHIPS;
            case "舰载机": return DatabaseHelper.TABLE_PLANE;
            case "主炮": return DatabaseHelper.TABLE_MAIN_GUN;
            default: return DatabaseHelper.TABLE_SHIPS;
        }
    }

    class AdminViewHolder extends RecyclerView.ViewHolder {
        private LinearLayout layoutFields;
        private Button btnDelete;

        public AdminViewHolder(View itemView) {
            super(itemView);
            layoutFields = itemView.findViewById(R.id.layout_fields);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }

        public void bind(ContentValues values, int position) {
            layoutFields.removeAllViews();

            // 为每个字段创建编辑框
            for (String key : values.keySet()) {
                Object value = values.get(key);

                LinearLayout fieldLayout = new LinearLayout(itemView.getContext());
                fieldLayout.setOrientation(LinearLayout.HORIZONTAL);
                fieldLayout.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));

                TextView label = new TextView(itemView.getContext());
                label.setText(key + ": ");
                label.setLayoutParams(new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1));

                EditText editText = new EditText(itemView.getContext());
                editText.setText(String.valueOf(value));
                editText.setLayoutParams(new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 2));

                editText.setOnFocusChangeListener((v, hasFocus) -> {
                    if (!hasFocus) {
                        String newValue = editText.getText().toString();
                        // 根据值的类型进行转换
                        Object oldValue = values.get(key);
                        if (oldValue instanceof Integer) {
                            try {
                                values.put(key, Integer.parseInt(newValue));
                            } catch (NumberFormatException e) {
                                values.put(key, 0);
                            }
                        } else if (oldValue instanceof Double) {
                            try {
                                values.put(key, Double.parseDouble(newValue));
                            } catch (NumberFormatException e) {
                                values.put(key, 0.0);
                            }
                        } else {
                            values.put(key, newValue);
                        }
                    }
                });

                fieldLayout.addView(label);
                fieldLayout.addView(editText);
                layoutFields.addView(fieldLayout);
            }

            btnDelete.setOnClickListener(v -> {
                dataList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, dataList.size() - position);
            });
        }
    }
}