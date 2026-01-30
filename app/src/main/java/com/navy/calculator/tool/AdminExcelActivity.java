package com.navy.calculator.tool;

import android.os.Bundle;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Arrays;
import java.util.List;

public class AdminExcelActivity extends AppCompatActivity {
    
    private DatabaseHelper dbHelper;
    private Spinner spinnerTables;
    private TableLayout tableLayout;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_excel);
        
        // 初始化数据库
        dbHelper = new DatabaseHelper(this);
        
        // 设置工具栏
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("数据库管理");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        // 初始化视图
        initViews();
        
        // 默认加载第一个表
        loadTableData(Constants.TABLE_SHIPS);
    }
    
    private void initViews() {
        spinnerTables = findViewById(R.id.spinner_tables);
        tableLayout = findViewById(R.id.table_layout);
        
        // 设置表格选择监听
        spinnerTables.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                String tableName = parent.getItemAtPosition(position).toString();
                loadTableData(tableName);
            }
            
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }
    
    private void loadTableData(String tableName) {
        // 清空表格
        tableLayout.removeAllViews();
        
        // 获取表数据
        android.database.Cursor cursor = dbHelper.getTableData(tableName);
        String[] columns = cursor.getColumnNames();
        
        // 创建表头
        TableRow headerRow = new TableRow(this);
        for (String column : columns) {
            TextView headerCell = createCell(ChineseMapping.getChineseColumnName(tableName, column));
            headerCell.setBackgroundColor(getResources().getColor(R.color.primary_color));
            headerCell.setTextColor(getResources().getColor(R.color.white));
            headerCell.setTypeface(null, android.graphics.Typeface.BOLD);
            headerRow.addView(headerCell);
        }
        tableLayout.addView(headerRow);
        
        // 创建数据行
        int rowNum = 0;
        while (cursor.moveToNext()) {
            TableRow dataRow = new TableRow(this);
            
            for (int i = 0; i < columns.length; i++) {
                String value = cursor.getString(i);
                TextView dataCell = createCell(value != null ? value : "");
                
                // 交替行背景色
                if (rowNum % 2 == 0) {
                    dataCell.setBackgroundColor(getResources().getColor(R.color.white));
                } else {
                    dataCell.setBackgroundColor(getResources().getColor(R.color.gray_light));
                }
                
                dataRow.addView(dataCell);
            }
            
            tableLayout.addView(dataRow);
            rowNum++;
        }
        
        cursor.close();
    }
    
    private TextView createCell(String text) {
        TextView cell = new TextView(this);
        cell.setText(text);
        cell.setPadding(
            getResources().getDimensionPixelSize(R.dimen.padding_medium),
            getResources().getDimensionPixelSize(R.dimen.padding_small),
            getResources().getDimensionPixelSize(R.dimen.padding_medium),
            getResources().getDimensionPixelSize(R.dimen.padding_small)
        );
        cell.setTextSize(getResources().getDimension(R.dimen.text_size_small));
        cell.setBackgroundResource(R.drawable.cell_border);
        
        TableRow.LayoutParams params = new TableRow.LayoutParams(
            0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        cell.setLayoutParams(params);
        
        return cell;
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}