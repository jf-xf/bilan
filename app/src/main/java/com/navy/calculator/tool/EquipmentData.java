package com.navy.calculator.tool;

public class EquipmentData {
    public enum EquipmentType {
        PLANE_FIGHTER,      // 战斗机
        PLANE_TORPEDO,      // 鱼雷机
        PLANE_BOMBER,       // 轰炸机
        PLANE_COMBINED,     // 组合类型
        MAIN_GUN_NORMAL,    // 普通主炮
        MAIN_GUN_AP,        // 穿甲弹
        MAIN_GUN_HE,        // 高爆弹
        MAIN_GUN_SPECIAL    // 特殊弹
    }
    
    private int id;
    private String name;
    private EquipmentType type;
    private double cooldown;
    private double reloadBonus;      // 装填加成
    private double aviationBonus;    // 航空加成
    private double firepowerBonus;   // 火力加成
    private double torpedoBonus;     // 雷击加成
    private double aaBonus;          // 防空加成
    
    // 构造方法
    public EquipmentData() {}
    
    public EquipmentData(String name, EquipmentType type, double cooldown) {
        this.name = name;
        this.type = type;
        this.cooldown = cooldown;
    }
    
    // Getter和Setter方法
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public EquipmentType getType() { return type; }
    public void setType(EquipmentType type) { this.type = type; }
    
    public double getCooldown() { return cooldown; }
    public void setCooldown(double cooldown) { this.cooldown = cooldown; }
    
    public double getReloadBonus() { return reloadBonus; }
    public void setReloadBonus(double reloadBonus) { this.reloadBonus = reloadBonus; }
    
    public double getAviationBonus() { return aviationBonus; }
    public void setAviationBonus(double aviationBonus) { this.aviationBonus = aviationBonus; }
    
    public double getFirepowerBonus() { return firepowerBonus; }
    public void setFirepowerBonus(double firepowerBonus) { this.firepowerBonus = firepowerBonus; }
    
    public double getTorpedoBonus() { return torpedoBonus; }
    public void setTorpedoBonus(double torpedoBonus) { this.torpedoBonus = torpedoBonus; }
    
    public double getAaBonus() { return aaBonus; }
    public void setAaBonus(double aaBonus) { this.aaBonus = aaBonus; }
}