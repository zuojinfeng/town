# 角色信息弹框功能实现文档

## 📋 功能概述

实现了一个可拖动、可缩放的角色信息弹框，当用户点击地图上的角色时，会显示该角色的详细信息。符合JavaFX地图渲染与交互优化规范和DTO模式使用规范。

## 🎯 核心功能特性

### 1. 点击检测
- **智能识别**：点击地图时自动检测是否点击了角色
- **优先级处理**：角色点击优先于地块点击
- **精确定位**：基于地图坐标系统准确检测角色位置

### 2. 弹框管理
- **唯一性**：每个角色最多只有一个信息弹框
- **状态管理**：自动管理弹框的显示和隐藏状态
- **资源清理**：窗口关闭时自动清理所有弹框

### 3. 拖动功能
- **标题栏拖动**：通过标题栏拖动弹框到任意位置
- **鼠标样式**：拖动时显示移动光标
- **流畅体验**：平滑的拖动体验

### 4. 缩放功能
- **滚轮缩放**：Ctrl + 滚轮进行缩放
- **按钮控制**：提供放大、缩小、重置按钮
- **范围限制**：缩放范围70%-200%
- **比例显示**：标题栏显示当前缩放比例

## 🏗️ 架构设计

### 文件结构
```
src/main/java/com/zuo/town/ui/
├── component/
│   └── CharacterInfoDialog.java    # 角色信息弹框组件
└── controller/
    └── MapViewController.java      # 地图控制器(已修改)
```

### 主要类说明

#### CharacterInfoDialog
- **职责**：可拖动、可缩放的角色信息显示弹框
- **特性**：
  - 无边框窗口设计
  - 集成UserInfoTool获取结构化信息
  - 支持实时刷新角色信息
  - 完整的缩放和拖动支持

#### MapViewController (已修改)
- **新增功能**：
  - 角色点击检测
  - 弹框生命周期管理
  - 点击事件优先级处理

## 🎮 用户交互说明

### 基本操作
1. **显示弹框**：左键点击地图上的角色
2. **拖动弹框**：在标题栏按住鼠标拖动
3. **关闭弹框**：点击右上角的"×"按钮

### 缩放操作
- **Ctrl + 滚轮**：自由缩放弹框
- **放大按钮**：点击"放大 (+)"按钮
- **缩小按钮**：点击"缩小 (-)"按钮  
- **重置大小**：点击"重置大小"按钮恢复默认尺寸

### 信息刷新
- **刷新按钮**：点击"刷新信息"按钮获取最新角色状态

## 💡 技术实现细节

### 1. 角色检测算法
```java
private ICharacter getCharacterAtPosition(int x, int y) {
    // 遍历所有角色，检查坐标匹配
    for (ICharacter character : gameManager.getCharacterMap().values()) {
        if (character.getCell() != null && 
            character.getCell().getX() == x && 
            character.getCell().getY() == y) {
            return character;
        }
    }
    return null;
}
```

### 2. DTO模式集成
- 使用`UserInfoTool`获取结构化的`CharacterInfoDTO`
- 通过`CharacterThreadLocal`设置当前角色上下文
- 利用DTO的`toString()`方法格式化显示信息

### 3. 拖动实现
```java
titleBar.setOnMousePressed(event -> {
    dragOffsetX = event.getSceneX();
    dragOffsetY = event.getSceneY();
});

titleBar.setOnMouseDragged(event -> {
    dialogStage.setX(event.getScreenX() - dragOffsetX);
    dialogStage.setY(event.getScreenY() - dragOffsetY);
});
```

### 4. 缩放实现
```java
private void scaleDialog(double scaleFactor) {
    double newScale = currentScale + scaleFactor;
    newScale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, newScale));
    
    rootPane.setScaleX(currentScale);
    rootPane.setScaleY(currentScale);
}
```

## 🔧 配置参数

### 缩放参数
- **最小缩放**：70% (MIN_SCALE = 0.7)
- **最大缩放**：200% (MAX_SCALE = 2.0)
- **缩放步长**：10% (SCALE_DELTA = 0.1)

### 窗口参数
- **默认大小**：400×500像素
- **样式**：无边框窗口
- **位置**：自动居中显示

## 📊 信息显示格式

弹框显示的角色信息包括：

```
=== 角色信息 ===
角色名称: 小人_1234
角色ID: 1

=== 状态信息 ===
健康值: 85.0/100.0
饱腹度: 92.5/100.0
金钱: 150.00

=== 任务状态 ===
当前任务: 移动
任务状态: 移动中

=== 位置信息 ===
当前位置: (15, 20)
地形类型: 森林
位置资源: 木头 (剩余: 85)

=== 背包资源 ===
木头: 25
石头: 10
水: 5
```

## 🎯 符合规范要求

### JavaFX地图渲染与交互优化规范
- ✅ 支持拖拽体验优化
- ✅ 使用CSS字体缩放
- ✅ 区域性缩放控制
- ✅ 实时响应操作
- ✅ 鼠标样式变化提示

### DTO模式使用规范  
- ✅ 使用DTO封装数据
- ✅ 工具方法返回结构化对象
- ✅ 便于AI理解和处理

### 开发规范汇总
- ✅ 严格遵循现有接口定义
- ✅ 不创建用户未定义的方法和类

## 🚀 使用示例

```java
// 在地图控制器中点击角色
mapCanvas.setOnMouseClicked(event -> {
    if (!isDragging && event.getButton() == MouseButton.PRIMARY) {
        int[] coords = mapRenderer.getMapCoordinateFromPixel(event.getX(), event.getY());
        ICharacter character = getCharacterAtPosition(coords[0], coords[1]);
        if (character != null) {
            showCharacterInfoDialog(character);
        }
    }
});
```

## 🔮 扩展可能性

1. **多语言支持**：支持界面语言切换
2. **主题定制**：支持自定义弹框主题和样式
3. **快捷键支持**：添加键盘快捷键操作
4. **信息导出**：支持将角色信息导出为文件
5. **实时更新**：自动刷新角色信息，无需手动点击刷新按钮

---

## 📝 总结

该功能成功实现了可拖动、可缩放的角色信息弹框，提供了良好的用户体验和完整的功能特性。完全符合项目的设计规范要求，为用户提供了直观、便捷的角色信息查看方式。