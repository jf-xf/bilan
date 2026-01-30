package com.navy.calculator.tool;

import android.text.TextUtils;
import android.widget.EditText;

public class InputValidator {
    
    public static boolean validateLevel(String levelStr) {
        if (TextUtils.isEmpty(levelStr)) {
            return false;
        }
        
        try {
            int level = Integer.parseInt(levelStr);
            return level >= Constants.MIN_LEVEL && level <= Constants.MAX_LEVEL;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static boolean validateBuffValue(String valueStr) {
        if (TextUtils.isEmpty(valueStr)) {
            return true; // 允许为空
        }
        
        try {
            double value = Double.parseDouble(valueStr);
            return value >= Constants.MIN_BUFF_VALUE && value <= Constants.MAX_BUFF_VALUE;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static boolean validateCatValue(String valueStr) {
        if (TextUtils.isEmpty(valueStr)) {
            return true; // 允许为空
        }
        
        try {
            double value = Double.parseDouble(valueStr);
            return value >= Constants.MIN_CAT_VALUE && value <= Constants.MAX_CAT_VALUE;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static boolean validateReloadValue(String reloadStr) {
        if (TextUtils.isEmpty(reloadStr)) {
            return false;
        }
        
        try {
            double reload = Double.parseDouble(reloadStr);
            return reload >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static String getLevelErrorMessage() {
        return String.format("等级必须在%d-%d之间", Constants.MIN_LEVEL, Constants.MAX_LEVEL);
    }
    
    public static String getBuffErrorMessage() {
        return String.format("Buff值必须在%.1f-%.1f之间", Constants.MIN_BUFF_VALUE, Constants.MAX_BUFF_VALUE);
    }
    
    public static String getCatErrorMessage() {
        return String.format("Cat值必须在%.1f-%.1f之间", Constants.MIN_CAT_VALUE, Constants.MAX_CAT_VALUE);
    }
}