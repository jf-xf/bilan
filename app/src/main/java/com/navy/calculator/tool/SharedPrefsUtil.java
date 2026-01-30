package com.navy.calculator.tool;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Map;

public class SharedPrefsUtil {
    
    private static final String PREFS_NAME = Constants.PREFS_NAME;
    private static final Gson gson = new Gson();
    
    /**
     * 保存配置
     */
    public static void saveConfig(Context context, int position, Map<String, Object> config) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        String configJson = gson.toJson(config);
        editor.putString(Constants.KEY_CONFIG_PREFIX + position, configJson);
        editor.putInt(Constants.KEY_CURRENT_POSITION, position);
        
        editor.apply();
    }
    
    /**
     * 加载配置
     */
    public static Map<String, Object> loadConfig(Context context, int position) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String configJson = prefs.getString(Constants.KEY_CONFIG_PREFIX + position, "");
        
        if (configJson.isEmpty()) {
            return null;
        }
        
        Type type = new TypeToken<Map<String, Object>>(){}.getType();
        return gson.fromJson(configJson, type);
    }
    
    /**
     * 获取当前位置
     */
    public static int getCurrentPosition(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(Constants.KEY_CURRENT_POSITION, 1);
    }
    
    /**
     * 清除所有配置
     */
    public static void clearAllConfigs(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
    }
}