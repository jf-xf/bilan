package com.navy.calculator.tool;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalculatorEngine {
    
    /**
     * 执行完整的计算流程
     */
    public static List<CalculationResult> calculateAll(
            double baseReload,
            double equipmentCD,
            List<BuffData> buffs,
            List<CatData> cats,
            String shipType,
            String axisType) {
        
        // 获取公式管理器
        FormulaManager formulaManager = FormulaManager.getInstance();
        
        // 1. 计算基础时间
        double totalReload = baseReload;
        FormulaManager.CalculationFormula baseFormula = 
            formulaManager.getBaseFormulaForShipType(shipType);
        
        // 根据船类型传递额外参数
        Map<String, Double> params = new HashMap<>();
        if ("战".equals(shipType) || "航战".equals(shipType)) {
            params.put("base_cd", 20.0); // 基础CD时间
        }
        
        double baseTime = baseFormula.calculate(totalReload, equipmentCD, params);
        
        // 2. 应用Buff
        double timeAfterBuffs = baseTime;
        for (BuffData buff : buffs) {
            if (buff != null && buff.value != 0) {
                FormulaManager.CalculationFormula buffFormula = 
                    formulaManager.getFormula("buff_application");
                timeAfterBuffs = buffFormula.calculate(timeAfterBuffs, buff.value);
            }
        }
        
        // 3. 应用Cat
        double timeAfterCats = timeAfterBuffs;
        for (CatData cat : cats) {
            if (cat != null && cat.value != 0) {
                FormulaManager.CalculationFormula catFormula = 
                    formulaManager.getFormula("cat_application");
                timeAfterCats = catFormula.calculate(timeAfterCats, cat.value);
            }
        }
        
        // 4. 应用轴系数
        double[] axisMultipliers = getAxisMultipliers(axisType);
        List<CalculationResult> results = new ArrayList<>();
        
        for (int i = 0; i < 3; i++) {
            FormulaManager.CalculationFormula axisFormula = 
                formulaManager.getFormula("axis_application");
            double displayTime = axisFormula.calculate(timeAfterCats, axisMultipliers[i]);
            
            // 实际时间（目前与显示时间相同）
            double actualTime = displayTime;
            
            CalculationResult result = new CalculationResult(i + 1, displayTime, actualTime);
            result.setFormulaUsed(baseFormula.getName());
            
            // 构建计算步骤详情
            StringBuilder steps = new StringBuilder();
            steps.append("1. 基础公式: ").append(baseFormula.getDescription())
                 .append("\n   结果: ").append(String.format("%.2f", baseTime)).append("秒");
            
            if (!buffs.isEmpty()) {
                steps.append("\n2. Buff应用: ");
                for (BuffData buff : buffs) {
                    steps.append(String.format("\n   %s: %.1f%%", buff.type, buff.value));
                }
                steps.append("\n   结果: ").append(String.format("%.2f", timeAfterBuffs)).append("秒");
            }
            
            if (!cats.isEmpty()) {
                steps.append("\n3. Cat应用: ");
                for (CatData cat : cats) {
                    steps.append(String.format("\n   %s: %.1f%%", cat.type, cat.value));
                }
                steps.append("\n   结果: ").append(String.format("%.2f", timeAfterCats)).append("秒");
            }
            
            steps.append("\n4. 轴系数: ").append(axisMultipliers[i])
                 .append("\n5. 最终结果: ").append(String.format("%.2f", displayTime)).append("秒");
            
            result.setCalculationSteps(steps.toString());
            results.add(result);
        }
        
        return results;
    }
    
    private static double[] getAxisMultipliers(String axisType) {
        switch (axisType) {
            case "20s轴":
                return new double[]{0.9, 1.0, 1.1};
            case "26s轴":
                return new double[]{0.85, 1.0, 1.15};
            default: // 无轴
                return new double[]{1.0, 1.0, 1.0};
        }
    }
    
    public static class BuffData {
        public String type;
        public double value;
        
        public BuffData(String type, double value) {
            this.type = type;
            this.value = value;
        }
    }
    
    public static class CatData {
        public String type;
        public double value;
        
        public CatData(String type, double value) {
            this.type = type;
            this.value = value;
        }
    }
}