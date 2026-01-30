package com.navy.calculator.tool;

public class CalculationResult {
    private int position;            // 位置（1,2,3）
    private double displayTime;      // 显示时间
    private double actualTime;       // 实际时间
    private String formulaUsed;      // 使用的公式
    private String calculationSteps; // 计算步骤详情
    
    // 构造方法
    public CalculationResult() {}
    
    public CalculationResult(int position, double displayTime, double actualTime) {
        this.position = position;
        this.displayTime = displayTime;
        this.actualTime = actualTime;
    }
    
    // Getter和Setter方法
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    
    public double getDisplayTime() { return displayTime; }
    public void setDisplayTime(double displayTime) { this.displayTime = displayTime; }
    
    public double getActualTime() { return actualTime; }
    public void setActualTime(double actualTime) { this.actualTime = actualTime; }
    
    public String getFormulaUsed() { return formulaUsed; }
    public void setFormulaUsed(String formulaUsed) { this.formulaUsed = formulaUsed; }
    
    public String getCalculationSteps() { return calculationSteps; }
    public void setCalculationSteps(String calculationSteps) { this.calculationSteps = calculationSteps; }
    
    /**
     * 格式化显示
     */
    public String formatDisplayTime() {
        return String.format("%.2f秒", displayTime);
    }
    
    public String formatActualTime() {
        return String.format("%.2f秒", actualTime);
    }
}