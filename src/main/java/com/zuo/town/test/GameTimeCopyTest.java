package com.zuo.town.test;

import com.zuo.town.core.time.GameTime;
import com.zuo.town.core.time.GameTimeImpl;

/**
 * GameTime copy方法测试程序
 * 验证copy方法是否正确创建对象副本
 */
public class GameTimeCopyTest {
    
    public static void main(String[] args) {
        System.out.println("=== GameTime Copy方法测试 ===");
        
        // 测试1: 默认时间的复制
        testDefaultTimeCopy();
        
        // 测试2: 特定时间的复制
        testSpecificTimeCopy();
        
        // 测试3: 复制后独立性验证
        testCopyIndependence();
        
        System.out.println("=== 测试完成 ===");
    }
    
    /**
     * 测试默认时间的复制
     */
    private static void testDefaultTimeCopy() {
        System.out.println("\n--- 测试1: 默认时间复制 ---");
        
        GameTime originalTime = new GameTimeImpl();
        GameTime copiedTime = originalTime.copy();
        
        System.out.println("原始时间:");
        printGameTime(originalTime);
        
        System.out.println("复制时间:");
        printGameTime(copiedTime);
        
        // 验证时间值是否相同
        boolean isEqual = compareGameTime(originalTime, copiedTime);
        System.out.println("时间值是否相同: " + isEqual);
        
        // 验证是否为不同对象
        boolean isDifferentObject = originalTime != copiedTime;
        System.out.println("是否为不同对象: " + isDifferentObject);
        
        if (isEqual && isDifferentObject) {
            System.out.println("✓ 默认时间复制测试通过");
        } else {
            System.out.println("✗ 默认时间复制测试失败");
        }
    }
    
    /**
     * 测试特定时间的复制
     */
    private static void testSpecificTimeCopy() {
        System.out.println("\n--- 测试2: 特定时间复制 ---");
        
        // 创建一个有特定总秒数的时间对象
        int testSeconds = 12345; // 任意测试值
        GameTime originalTime = new GameTimeImpl(testSeconds);
        GameTime copiedTime = originalTime.copy();
        
        System.out.println("原始时间 (总秒数: " + testSeconds + "):");
        printGameTime(originalTime);
        
        System.out.println("复制时间:");
        printGameTime(copiedTime);
        
        // 验证时间值是否相同
        boolean isEqual = compareGameTime(originalTime, copiedTime);
        System.out.println("时间值是否相同: " + isEqual);
        
        if (isEqual) {
            System.out.println("✓ 特定时间复制测试通过");
        } else {
            System.out.println("✗ 特定时间复制测试失败");
        }
    }
    
    /**
     * 测试复制后的独立性
     */
    private static void testCopyIndependence() {
        System.out.println("\n--- 测试3: 复制对象独立性验证 ---");
        
        GameTime originalTime = new GameTimeImpl(5000);
        GameTime copiedTime = originalTime.copy();
        
        System.out.println("修改前:");
        System.out.println("原始时间:");
        printGameTime(originalTime);
        System.out.println("复制时间:");
        printGameTime(copiedTime);
        
        // 修改原始时间
        originalTime.addActualSecond(1000);
        
        System.out.println("\n修改原始时间后:");
        System.out.println("原始时间 (增加1000秒后):");
        printGameTime(originalTime);
        System.out.println("复制时间 (应该保持不变):");
        printGameTime(copiedTime);
        
        // 验证复制的时间没有被影响
        boolean isIndependent = !compareGameTime(originalTime, copiedTime);
        System.out.println("复制对象是否独立: " + isIndependent);
        
        if (isIndependent) {
            System.out.println("✓ 对象独立性测试通过");
        } else {
            System.out.println("✗ 对象独立性测试失败");
        }
    }
    
    /**
     * 打印游戏时间信息
     */
    private static void printGameTime(GameTime gameTime) {
        System.out.printf("  年: %d, 日: %d, 时: %d, 分: %d, 状态: %s, 运行天数: %d\n",
                         gameTime.getYear(),
                         gameTime.getDay(),
                         gameTime.getHour(),
                         gameTime.getMinute(),
                         gameTime.getState() == 1 ? "白天" : "夜晚",
                         gameTime.getRunDay());
    }
    
    /**
     * 比较两个GameTime对象的时间值是否相同
     */
    private static boolean compareGameTime(GameTime time1, GameTime time2) {
        return time1.getYear() == time2.getYear() &&
               time1.getDay() == time2.getDay() &&
               time1.getHour() == time2.getHour() &&
               time1.getMinute() == time2.getMinute() &&
               time1.getSecond() == time2.getSecond() &&
               time1.getState() == time2.getState() &&
               time1.getRunDay() == time2.getRunDay();
    }
}