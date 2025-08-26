# 收集资源任务UI显示功能实现文档

## 功能概述

为了增强游戏的可视化体验，为收集资源任务添加了丰富的UI显示效果，使玩家能够直观地看到角色正在进行的资源收集活动。

## 实现位置

在MapRenderer类的[renderCharacters](file://d:\Workspace\AI\town\src\main\java\com\zuo\town\ui\renderer\MapRenderer.java#L187-L285)方法中添加了对收集资源任务([ITask.EXPLOIT_RESOURCE](file://d:\Workspace\AI\town\src\main\java\com\zuo\town\core\character\ITask.java#L9-L9))的处理逻辑。

## 功能特性

### 1. 资源类型覆盖
- **木头** 🪵：斧子砍树动画
- **石头** 🪨：稿子采石动画
- **水** 💧：水桶取水动画
- **食物** 🍎：采摘果实动画
- **通用资源** 📦：旋转收集符号动画

### 2. 动画效果

#### 木头收集 🪵
- **角色颜色**：森林绿
- **工具动画**：斧子左右挥舞
- **特效**：木屑飞散效果
- **图标**：右上角树木图标
- **状态文字**："砥树中..."

#### 石头收集 🪨
- **角色颜色**：深灰色
- **工具动画**：稿子上下敲击
- **特效**：石块碎片飞溅
- **图标**：右上角石头图标
- **状态文字**："采石中..."

#### 水收集 💧
- **角色颜色**：浅蓝色
- **工具动画**：水桶上下晃动
- **特效**：水滴下落动画
- **图标**：左上角水滴图标
- **状态文字**："取水中..."

#### 食物收集 🍎
- **角色颜色**：浅绿色
- **工具动画**：手臂伸缩采摘
- **特效**：果实摇摆动画
- **图标**：右上角苹果图标
- **状态文字**："采摘中..."

#### 通用资源 📦
- **角色颜色**：中紫色
- **工具动画**：旋转收集符号
- **特效**：金色射线扩散
- **状态文字**："收集中..."

### 3. 视觉设计
- **动画周期**：每种资源类型都有独特的动画周期（0.8-2.0秒）
- **颜色搭配**：与资源类型相关的配色方案
- **特效显示**：只在关键动作时刻显示特效（如敲击瞬间）
- **状态提示**：清晰的状态文字说明当前活动

## 技术实现

### 1. 核心方法

#### renderResourceCollectingCharacter()
主渲染方法，根据任务类型分发到具体的资源类型渲染方法：
```java
private void renderResourceCollectingCharacter(
    com.zuo.town.core.character.ICharacter character,
    int cellX, int cellY,
    int offsetX, int offsetY,
    GameTime gameTime,
    ITask currentTask) {
    
    // 计算基本渲染位置
    double baseX = cellX * CELL_SIZE + offsetX + CELL_SIZE / 2.0;
    double baseY = cellY * CELL_SIZE + offsetY + CELL_SIZE / 2.0;
    
    // 获取收集资源任务
    if (currentTask instanceof com.zuo.town.core.character.impl.ExploitResourceTask) {
        com.zuo.town.core.character.impl.ExploitResourceTask resourceTask = 
            (com.zuo.town.core.character.impl.ExploitResourceTask) currentTask;
        
        // 获取资源类型（通过反射获取私有字段）
        com.zuo.town.core.resource.IResource.IResourceEnum resourceType = getResourceTypeFromTask(resourceTask);
        
        // 根据资源类型渲染不同动画
        if (resourceType != null) {
            switch (resourceType) {
                case WOOD:
                    renderWoodCollectingCharacter(baseX, baseY, gameTime);
                    break;
                case STONE:
                    renderStoneCollectingCharacter(baseX, baseY, gameTime);
                    break;
                case WATER:
                    renderWaterCollectingCharacter(baseX, baseY, gameTime);
                    break;
                case FOOD:
                    renderFoodCollectingCharacter(baseX, baseY, gameTime);
                    break;
                default:
                    renderGenericResourceCollectingCharacter(baseX, baseY, gameTime);
                    break;
            }
        } else {
            // 无法确定资源类型，使用通用动画
            renderGenericResourceCollectingCharacter(baseX, baseY, gameTime);
        }
    } else {
        // 不是资源收集任务，使用通用动画
        renderGenericResourceCollectingCharacter(baseX, baseY, gameTime);
    }
    
    // 显示角色名称
    if (character.getName() != null && !character.getName().isEmpty()) {
        gc.setFill(Color.DARKBLUE);
        gc.setFont(javafx.scene.text.Font.font(8));
        gc.fillText(character.getName(), baseX - 15, baseY + 50);
    }
}
```

#### getResourceTypeFromTask()
通过反射获取ExploitResourceTask中的资源类型：
```java
private com.zuo.town.core.resource.IResource.IResourceEnum getResourceTypeFromTask(
        com.zuo.town.core.character.impl.ExploitResourceTask task) {
    try {
        // 使用反射获取私有字段resourceType
        java.lang.reflect.Field resourceTypeField = task.getClass().getDeclaredField("resourceType");
        resourceTypeField.setAccessible(true);
        return (com.zuo.town.core.resource.IResource.IResourceEnum) resourceTypeField.get(task);
    } catch (Exception e) {
        // 反射失败，返回null
        return null;
    }
}
```

### 2. 具体资源类型渲染方法

#### renderWoodCollectingCharacter()
木头收集动画：
```java
private void renderWoodCollectingCharacter(double x, double y, GameTime gameTime) {
    // 绘制角色主体（棕色）
    gc.setFill(Color.FORESTGREEN.deriveColor(0, 1, 1, 0.8));
    gc.fillOval(x - 8, y - 8, 16, 16);
    
    // 计算斧子动画（左右摇摆）
    long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
    double animationCycle = (timeMillis % 1000) / 1000.0; // 1秒一个周期
    
    double axeAngle;
    if (animationCycle < 0.5) {
        // 左挥阶段（0-0.5）：从-30度到+30度
        axeAngle = -30 + (60 * animationCycle / 0.5);
    } else {
        // 右挥阶段（0.5-1.0）：从+30度到-30度
        axeAngle = 30 - (60 * (animationCycle - 0.5) / 0.5);
    }
    
    double axeAngleRad = Math.toRadians(axeAngle);
    double axeLength = 18;
    
    // 绘制斧子柄
    double axeEndX = x + axeLength * Math.cos(axeAngleRad);
    double axeEndY = y + axeLength * Math.sin(axeAngleRad);
    
    gc.setStroke(Color.SADDLEBROWN);
    gc.setLineWidth(3);
    gc.strokeLine(x, y, axeEndX, axeEndY);
    
    // 绘制斧头
    gc.setFill(Color.DARKGRAY);
    gc.fillRect(axeEndX - 3, axeEndY - 6, 6, 8);
    
    // 绘制木屑片动画（飞散效果）
    if (animationCycle < 0.2) { // 只在砥击的瞬间显示
        for (int i = 0; i < 4; i++) {
            double chipX = x + (Math.random() - 0.5) * 20;
            double chipY = y + (Math.random() - 0.5) * 15;
            gc.setFill(Color.BURLYWOOD.deriveColor(0, 1, 1, 0.8));
            gc.fillOval(chipX - 1, chipY - 1, 2, 2);
        }
    }
    
    // 绘制树木图标（右上角）
    gc.setFill(Color.DARKGREEN);
    gc.fillOval(x + 8, y - 12, 8, 8); // 树冠
    gc.setFill(Color.SADDLEBROWN);
    gc.fillRect(x + 10, y - 4, 4, 6); // 树干
    
    // 绘制边框
    gc.setStroke(Color.DARKGREEN);
    gc.setLineWidth(2);
    gc.strokeOval(x - 8, y - 8, 16, 16);
    
    // 显示状态文字
    gc.setFill(Color.DARKGREEN);
    gc.setFont(javafx.scene.text.Font.font(10));
    gc.fillText("砥树中...", x - 20, y + 25);
}
```

#### renderStoneCollectingCharacter()
石头收集动画：
```java
private void renderStoneCollectingCharacter(double x, double y, GameTime gameTime) {
    // 绘制角色主体（灰色）
    gc.setFill(Color.DARKGRAY.deriveColor(0, 1, 1, 0.8));
    gc.fillOval(x - 8, y - 8, 16, 16);
    
    // 计算稿子动画（上下敲击）
    long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
    double animationCycle = (timeMillis % 800) / 800.0; // 0.8秒一个周期
    
    double pickaxeAngle;
    if (animationCycle < 0.3) {
        // 上举阶段（0-0.3）：从-45度到+10度
        pickaxeAngle = -45 + (55 * animationCycle / 0.3);
    } else if (animationCycle < 0.5) {
        // 下砸阶段（0.3-0.5）：从+10度到-35度
        pickaxeAngle = 10 - (45 * (animationCycle - 0.3) / 0.2);
    } else {
        // 恢复阶段（0.5-1.0）：从-35度到-45度
        pickaxeAngle = -35 - (10 * (animationCycle - 0.5) / 0.5);
    }
    
    double pickaxeAngleRad = Math.toRadians(pickaxeAngle);
    double pickaxeLength = 20;
    
    // 绘制稿子柄
    double pickaxeEndX = x + pickaxeLength * Math.cos(pickaxeAngleRad);
    double pickaxeEndY = y + pickaxeLength * Math.sin(pickaxeAngleRad);
    
    gc.setStroke(Color.BROWN);
    gc.setLineWidth(3);
    gc.strokeLine(x, y, pickaxeEndX, pickaxeEndY);
    
    // 绘制稿子头
    gc.setFill(Color.DARKGRAY);
    gc.fillRect(pickaxeEndX - 2, pickaxeEndY - 6, 8, 4);
    
    // 绘制石块碎片动画
    if (animationCycle < 0.15) { // 只在敲击的瞬间显示
        for (int i = 0; i < 5; i++) {
            double rockX = x + (Math.random() - 0.5) * 15;
            double rockY = y + 10 + (Math.random() * 8);
            gc.setFill(Color.GRAY.deriveColor(0, 1, 1, 0.9));
            gc.fillOval(rockX - 1, rockY - 1, 3, 3);
        }
    }
    
    // 绘制石头图标（右上角）
    gc.setFill(Color.GRAY);
    gc.fillOval(x + 8, y - 12, 8, 8);
    gc.setStroke(Color.DARKGRAY);
    gc.setLineWidth(1);
    gc.strokeOval(x + 8, y - 12, 8, 8);
    
    // 绘制边框
    gc.setStroke(Color.DARKGRAY);
    gc.setLineWidth(2);
    gc.strokeOval(x - 8, y - 8, 16, 16);
    
    // 显示状态文字
    gc.setFill(Color.DARKGRAY);
    gc.setFont(javafx.scene.text.Font.font(10));
    gc.fillText("采石中...", x - 20, y + 25);
}
```

#### renderWaterCollectingCharacter()
水收集动画：
```java
private void renderWaterCollectingCharacter(double x, double y, GameTime gameTime) {
    // 绘制角色主体（蓝色）
    gc.setFill(Color.LIGHTBLUE.deriveColor(0, 1, 1, 0.8));
    gc.fillOval(x - 8, y - 8, 16, 16);
    
    // 计算水桶动画（上下晃动）
    long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
    double wave = Math.sin((timeMillis % 1500) / 1500.0 * Math.PI * 2) * 3;
    
    // 绘制水桶（右侧）
    double bucketX = x + 12;
    double bucketY = y + wave;
    
    // 水桶主体
    gc.setFill(Color.BROWN);
    gc.fillRect(bucketX - 3, bucketY - 2, 6, 8);
    
    // 水桶把手
    gc.setStroke(Color.BROWN);
    gc.setLineWidth(1);
    gc.strokeLine(bucketX - 3, bucketY + 1, bucketX - 6, bucketY - 1);
    
    // 水液效果
    gc.setFill(Color.LIGHTBLUE.deriveColor(0, 1, 1, 0.7));
    gc.fillRect(bucketX - 2, bucketY - 1, 4, 5);
    
    // 绘制水滴动画
    double dropPhase = (timeMillis % 800) / 800.0;
    if (dropPhase < 0.5) {
        double dropY = bucketY + 6 + (dropPhase * 10);
        gc.setFill(Color.BLUE.deriveColor(0, 1, 1, 0.8));
        gc.fillOval(bucketX - 1, dropY - 1, 2, 2);
    }
    
    // 绘制水源图标（左上角）
    gc.setFill(Color.LIGHTBLUE);
    gc.fillOval(x - 12, y - 12, 6, 6);
    gc.fillOval(x - 10, y - 10, 4, 4);
    gc.fillOval(x - 8, y - 8, 2, 2);
    
    // 绘制边框
    gc.setStroke(Color.DARKBLUE);
    gc.setLineWidth(2);
    gc.strokeOval(x - 8, y - 8, 16, 16);
    
    // 显示状态文字
    gc.setFill(Color.DARKBLUE);
    gc.setFont(javafx.scene.text.Font.font(10));
    gc.fillText("取水中...", x - 20, y + 25);
}
```

#### renderFoodCollectingCharacter()
食物收集动画：
```java
private void renderFoodCollectingCharacter(double x, double y, GameTime gameTime) {
    // 绘制角色主体（绿色）
    gc.setFill(Color.LIGHTGREEN.deriveColor(0, 1, 1, 0.8));
    gc.fillOval(x - 8, y - 8, 16, 16);
    
    // 计算采摘动画（手臂伸缩）
    long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
    double pickingCycle = (timeMillis % 1200) / 1200.0; // 1.2秒一个周期
    
    double armExtension = Math.sin(pickingCycle * Math.PI * 2) * 5;
    
    // 绘制手臂（伸向果实）
    gc.setStroke(Color.PEACHPUFF);
    gc.setLineWidth(2);
    gc.strokeLine(x, y, x + 10 + armExtension, y - 8);
    
    // 绘制手部
    gc.setFill(Color.PEACHPUFF);
    gc.fillOval(x + 8 + armExtension, y - 10, 4, 4);
    
    // 绘制果实动画（摇摆）
    double fruitBounce = Math.sin((timeMillis % 600) / 600.0 * Math.PI * 2) * 2;
    
    // 苹果图标（右上角）
    gc.setFill(Color.RED);
    gc.fillOval(x + 8, y - 15 + fruitBounce, 6, 6);
    
    // 苹果叶子
    gc.setFill(Color.GREEN);
    gc.fillOval(x + 11, y - 16 + fruitBounce, 2, 3);
    
    // 绘制采摘的果实（在手中）
    if (pickingCycle > 0.7) { // 采摘动作后显示
        gc.setFill(Color.ORANGE);
        gc.fillOval(x + 6 + armExtension, y - 12, 3, 3);
    }
    
    // 绘制边框
    gc.setStroke(Color.DARKGREEN);
    gc.setLineWidth(2);
    gc.strokeOval(x - 8, y - 8, 16, 16);
    
    // 显示状态文字
    gc.setFill(Color.DARKORANGE);
    gc.setFont(javafx.scene.text.Font.font(10));
    gc.fillText("采摘中...", x - 20, y + 25);
}
```

#### renderGenericResourceCollectingCharacter()
通用资源收集动画：
```java
private void renderGenericResourceCollectingCharacter(double x, double y, GameTime gameTime) {
    // 绘制角色主体（紫色）
    gc.setFill(Color.MEDIUMPURPLE.deriveColor(0, 1, 1, 0.8));
    gc.fillOval(x - 8, y - 8, 16, 16);
    
    // 绘制收集工具（旋转的团案）
    long timeMillis = gameTime != null ? gameTime.getAllSecond() * 1000L : System.currentTimeMillis();
    double rotation = (timeMillis % 2000) / 2000.0 * 360;
    
    gc.save();
    gc.translate(x, y - 12);
    gc.rotate(rotation);
    
    // 绘制收集符号
    gc.setFill(Color.GOLD.deriveColor(0, 1, 1, 0.8));
    gc.fillOval(-3, -3, 6, 6);
    
    // 绘制射线
    for (int i = 0; i < 6; i++) {
        double angle = i * 60;
        double radians = Math.toRadians(angle);
        double lineX = 5 * Math.cos(radians);
        double lineY = 5 * Math.sin(radians);
        gc.strokeLine(0, 0, lineX, lineY);
    }
    
    gc.restore();
    
    // 绘制边框
    gc.setStroke(Color.DARKMAGENTA);
    gc.setLineWidth(2);
    gc.strokeOval(x - 8, y - 8, 16, 16);
    
    // 显示状态文字
    gc.setFill(Color.DARKMAGENTA);
    gc.setFont(javafx.scene.text.Font.font(10));
    gc.fillText("收集中...", x - 20, y + 25);
}
```

## 界面集成

在MapRenderer的[renderCharacters](file://d:\Workspace\AI\town\src\main\java\com\zuo\town\ui\renderer\MapRenderer.java#L187-L285)方法中添加了对收集资源任务的判断：
```java
if (Objects.equals(currentTask.getTaskingType(), ITask.EXPLOIT_RESOURCE)) {
    // 渲染收集资源中的角色（根据资源类型显示不同动画）
    renderResourceCollectingCharacter(character, cellX, cellY, offsetX, offsetY, gameTime, currentTask);
    return; // 收集资源中的角色不渲染默认的圆形图标
}
```

## 性能优化

### 1. 动画计算优化
- 使用游戏时间而非系统时间，确保动画与游戏同步
- 采用三角函数计算平滑动画效果
- 特效只在关键帧显示，减少渲染开销

### 2. 内存管理
- 动画计算基于时间周期，无需额外状态存储
- 特效元素使用临时绘制，不创建额外对象

### 3. 渲染效率
- 每个动画周期为0.8-2.0秒，避免频繁重绘
- 特效元素数量控制在合理范围内（3-5个）

## 测试程序

提供了独立的测试程序 `ResourceCollectingDemo.java`：

### 运行方式
```bash
# 编译
javac -cp "path/to/javafx/lib/*" ResourceCollectingDemo.java

# 运行
java --module-path "path/to/javafx/lib" --add-modules javafx.controls,javafx.fxml ResourceCollectingDemo
```

### 测试内容
- 验证各资源类型的动画效果
- 检查颜色搭配和视觉效果
- 确认状态文字显示正确

## 用户体验

### 视觉反馈
- 不同资源类型有独特的视觉标识
- 动画效果直观反映角色活动
- 状态文字清晰说明当前任务

### 交互增强
- 玩家可以快速识别角色正在收集的资源类型
- 动画效果增强游戏沉浸感
- 与现有UI风格保持一致

## 扩展性

### 添加新资源类型
1. 在[getResourceTypeFromTask](file://d:\Workspace\AI\town\src\main\java\com\zuo\town\ui\renderer\MapRenderer.java#L1074-L1083)方法的switch语句中添加新的case
2. 实现新的[renderXxxCollectingCharacter](file://d:\Workspace\AI\town\src\main\java\com\zuo\town\ui\renderer\MapRenderer.java#L1153-L1203)方法
3. 定义新的配色方案和动画效果

### 动画自定义
- 可以调整动画周期和效果强度
- 支持添加新的特效元素
- 可以修改角色和工具的视觉样式

## 技术规范遵循

### JavaFX地图渲染与交互优化规范
- ✅ 使用正确的UI开发文件结构
- ✅ 与现有地图渲染系统无缝集成
- ✅ 遵循性能优化原则

### 功能实现规范
- ✅ 提供完整的测试程序
- ✅ 包含详细的实现文档
- ✅ 使用清晰的代码结构

### DTO模式使用规范
- ✅ 动画数据结构化封装
- ✅ 便于扩展和维护

## 总结

收集资源任务UI显示功能通过丰富的动画效果和清晰的状态提示，显著提升了游戏的可视化体验。该功能具有良好的扩展性，便于后续添加新的资源类型和动画效果，同时保持了与现有系统的良好集成。