package com.navy.calculator.tool;

import java.util.HashMap;
import java.util.Map;

public class ChineseMapping {
    
    private static final Map<String, String> SHIP_COLUMN_NAMES_CN = new HashMap<>();
    private static final Map<String, String> PLANE_COLUMN_NAMES_CN = new HashMap<>();
    private static final Map<String, String> MAIN_GUN_COLUMN_NAMES_CN = new HashMap<>();
    
    static {
        // 船只表列名映射
        SHIP_COLUMN_NAMES_CN.put("id", "ID");
        SHIP_COLUMN_NAMES_CN.put("name", "船名");
        SHIP_COLUMN_NAMES_CN.put("type", "类型");
        SHIP_COLUMN_NAMES_CN.put("level_1_reload", "1级装填");
        SHIP_COLUMN_NAMES_CN.put("level_100_reload", "100级装填");
        SHIP_COLUMN_NAMES_CN.put("level_120_reload", "120级装填");
        SHIP_COLUMN_NAMES_CN.put("level_125_reload", "125级装填");
        SHIP_COLUMN_NAMES_CN.put("equipment_slots", "装备槽位");
        SHIP_COLUMN_NAMES_CN.put("equipment_slot_types", "槽位类型");
        
        // 舰载机表列名映射
        PLANE_COLUMN_NAMES_CN.put("id", "ID");
        PLANE_COLUMN_NAMES_CN.put("name", "名称");
        PLANE_COLUMN_NAMES_CN.put("type", "类型");
        PLANE_COLUMN_NAMES_CN.put("cooldown", "冷却时间");
        PLANE_COLUMN_NAMES_CN.put("reload_bonus", "装填加成");
        PLANE_COLUMN_NAMES_CN.put("aviation_bonus", "航空加成");
        PLANE_COLUMN_NAMES_CN.put("firepower_bonus", "火力加成");
        PLANE_COLUMN_NAMES_CN.put("torpedo_bonus", "雷击加成");
        PLANE_COLUMN_NAMES_CN.put("aa_bonus", "防空加成");
        
        // 主炮表列名映射
        MAIN_GUN_COLUMN_NAMES_CN.put("id", "ID");
        MAIN_GUN_COLUMN_NAMES_CN.put("name", "名称");
        MAIN_GUN_COLUMN_NAMES_CN.put("type", "类型");
        MAIN_GUN_COLUMN_NAMES_CN.put("cooldown", "冷却时间");
        MAIN_GUN_COLUMN_NAMES_CN.put("reload_bonus", "装填加成");
        MAIN_GUN_COLUMN_NAMES_CN.put("firepower_bonus", "火力加成");
        MAIN_GUN_COLUMN_NAMES_CN.put("hit_rate_bonus", "命中加成");
        MAIN_GUN_COLUMN_NAMES_CN.put("armor_piercing", "穿甲值");
    }
    
    /**
     * 获取中文列名
     */
    public static String getChineseColumnName(String tableName, String columnName) {
        switch (tableName) {
            case Constants.TABLE_SHIPS:
                return SHIP_COLUMN_NAMES_CN.getOrDefault(columnName, columnName);
            case Constants.TABLE_PLANES:
                return PLANE_COLUMN_NAMES_CN.getOrDefault(columnName, columnName);
            case Constants.TABLE_MAIN_GUNS:
                return MAIN_GUN_COLUMN_NAMES_CN.getOrDefault(columnName, columnName);
            case Constants.TABLE_HISTORY:
                return getHistoryColumnName(columnName);
            default:
                return columnName;
        }
    }
    
    private static String getHistoryColumnName(String columnName) {
        switch (columnName) {
            case "id": return "ID";
            case "timestamp": return "时间戳";
            case "position": return "位置";
            case "ship_name": return "船名";
            case "ship_type": return "船类型";
            case "level": return "等级";
            case "affection": return "好感度";
            case "reload": return "装填值";
            case "equipment_data": return "装备数据";
            case "buff_data": return "Buff数据";
            case "cat_data": return "Cat数据";
            case "axis_type": return "轴类型";
            case "results": return "计算结果";
            case "calculation_details": return "计算详情";
            default: return columnName;
        }
    }
    
    /**
     * 获取表的中文名称
     */
    public static String getTableNameCN(String tableName) {
        switch (tableName) {
            case Constants.TABLE_SHIPS: return "船只表";
            case Constants.TABLE_PLANES: return "舰载机表";
            case Constants.TABLE_MAIN_GUNS: return "主炮表";
            case Constants.TABLE_HISTORY: return "历史记录表";
            default: return tableName;
        }
    }
}