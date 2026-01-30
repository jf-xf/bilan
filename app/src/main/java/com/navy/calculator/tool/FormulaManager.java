package com.navy.calculator.tool;

import java.util.HashMap;
import java.util.Map;

public class FormulaManager {
    
    // 单例模式
    private static FormulaManager instance;
    private Map<String, CalculationFormula> formulas;
    
    private FormulaManager() {
        formulas = new HashMap<>();
        initializeDefaultFormulas();
    }
    
    public static synchronized FormulaManager getInstance() {
        if (instance == null) {
            instance = new FormulaManager();
        }
        return instance;
    }
    
    /**
     * 初始化默认公式
     */
    private void initializeDefaultFormulas() {
        // 航母基础公式
        formulas.put("carrier_base", new CalculationFormula() {
            @Override
            public double calculate(double value1, double value2) {
                // 航母基础公式: T = 150 / (R + 100)
                double reload = value1;
                double equipmentCD = value2;
                double baseTime = 150.0 / (reload + 100);
                return baseTime + equipmentCD;
            }
            
            @Override
            public double calculate(double value1, double value2, Map<String, Double> params) {
                // 这里直接调用两个参数的版本
                return calculate(value1, value2);
            }
            
            @Override
            public String getName() {
                return "航母基础公式";
            }
            
            @Override
            public String getDescription() {
                return "T = 150 / (R + 100) + 装备CD";
            }
        });
        
        // 战列舰基础公式
        formulas.put("battleship_base", new CalculationFormula() {
            @Override
            public double calculate(double reload, double equipmentCD) {
                // 战列舰基础公式: T = 基础CD * 100 / (R + 100)
                double baseCD = 20.0; // 默认基础CD 20秒
                double baseTime = baseCD * 100.0 / (reload + 100);
                return baseTime + equipmentCD;
            }
            
            @Override
            public double calculate(double value1, double value2, Map<String, Double> params) {
                // 可以使用params获取额外参数
                double baseCD = params != null && params.containsKey("base_cd") ? 
                               params.get("base_cd") : 20.0;
                double reload = value1;
                double equipmentCD = value2;
                double baseTime = baseCD * 100.0 / (reload + 100);
                return baseTime + equipmentCD;
            }
            
            @Override
            public String getName() {
                return "战列舰基础公式";
            }
            
            @Override
            public String getDescription() {
                return "T = 基础CD * 100 / (R + 100) + 装备CD";
            }
        });
        
        // 航战基础公式（混合）
        formulas.put("aviation_battleship_base", new CalculationFormula() {
            @Override
            public double calculate(double reload, double equipmentCD) {
                // 航战公式：取航母和战列舰的加权平均
                double carrierWeight = 0.5;
                double battleshipWeight = 0.5;
                
                // 航母部分
                double carrierTime = 150.0 / (reload + 100);
                // 战列舰部分
                double battleshipCD = 20.0;
                double battleshipTime = battleshipCD * 100.0 / (reload + 100);
                
                // 加权计算
                double baseTime = carrierTime * carrierWeight + battleshipTime * battleshipWeight;
                return baseTime + equipmentCD;
            }
            
            @Override
            public double calculate(double value1, double value2, Map<String, Double> params) {
                double reload = value1;
                double equipmentCD = value2;
                double carrierWeight = params != null && params.containsKey("carrier_weight") ? 
                                     params.get("carrier_weight") : 0.5;
                double battleshipWeight = params != null && params.containsKey("battleship_weight") ? 
                                        params.get("battleship_weight") : 0.5;
                double battleshipCD = params != null && params.containsKey("base_cd") ? 
                                    params.get("base_cd") : 20.0;
                
                // 航母部分
                double carrierTime = 150.0 / (reload + 100);
                // 战列舰部分
                double battleshipTime = battleshipCD * 100.0 / (reload + 100);
                
                // 加权计算
                double baseTime = carrierTime * carrierWeight + battleshipTime * battleshipWeight;
                return baseTime + equipmentCD;
            }
            
            @Override
            public String getName() {
                return "航战基础公式";
            }
            
            @Override
            public String getDescription() {
                return "T = (航母公式 * 权重 + 战列舰公式 * 权重) + 装备CD";
            }
        });
        
        // Buff应用公式
        formulas.put("buff_application", new CalculationFormula() {
            @Override
            public double calculate(double baseTime, double buffValue) {
                // buffValue 为百分比值，如 10 表示 10%
                return baseTime / (1 + buffValue / 100.0);
            }
            
            @Override
            public double calculate(double value1, double value2, Map<String, Double> params) {
                return calculate(value1, value2);
            }
            
            @Override
            public String getName() {
                return "Buff应用公式";
            }
            
            @Override
            public String getDescription() {
                return "时间 = 基础时间 / (1 + Buff% / 100)";
            }
        });
        
        // Cat应用公式
        formulas.put("cat_application", new CalculationFormula() {
            @Override
            public double calculate(double baseTime, double catValue) {
                // catValue 为百分比值，如 5 表示 5%
                return baseTime * (1 - catValue / 100.0);
            }
            
            @Override
            public double calculate(double value1, double value2, Map<String, Double> params) {
                return calculate(value1, value2);
            }
            
            @Override
            public String getName() {
                return "Cat应用公式";
            }
            
            @Override
            public String getDescription() {
                return "时间 = 基础时间 * (1 - Cat% / 100)";
            }
        });
        
        // 轴系数应用公式
        formulas.put("axis_application", new CalculationFormula() {
            @Override
            public double calculate(double baseTime, double axisMultiplier) {
                return baseTime * axisMultiplier;
            }
            
            @Override
            public double calculate(double value1, double value2, Map<String, Double> params) {
                return calculate(value1, value2);
            }
            
            @Override
            public String getName() {
                return "轴系数公式";
            }
            
            @Override
            public String getDescription() {
                return "时间 = 基础时间 * 轴系数";
            }
        });
    }
    
    /**
     * 添加自定义公式
     */
    public void addFormula(String key, CalculationFormula formula) {
        formulas.put(key, formula);
    }
    
    /**
     * 获取公式
     */
    public CalculationFormula getFormula(String key) {
        return formulas.get(key);
    }
    
    /**
     * 获取所有公式名称
     */
    public String[] getAllFormulaNames() {
        return formulas.keySet().toArray(new String[0]);
    }
    
    /**
     * 根据船类型获取对应的基础公式
     */
    public CalculationFormula getBaseFormulaForShipType(String shipType) {
        switch (shipType) {
            case "航":
                return formulas.get("carrier_base");
            case "战":
                return formulas.get("battleship_base");
            case "航战":
                return formulas.get("aviation_battleship_base");
            default:
                return formulas.get("carrier_base"); // 默认使用航母公式
        }
    }
    
    /**
     * 计算接口
     */
    public interface CalculationFormula {
        // 两个参数的计算方法（必须实现）
        double calculate(double value1, double value2);
        
        // 三个参数的计算方法（带额外参数）
        double calculate(double value1, double value2, Map<String, Double> params);
        
        String getName();
        
        String getDescription();
    }
}