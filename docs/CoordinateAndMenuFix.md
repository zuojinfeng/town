# 坐标系和右键菜单修复说明

## 修复的问题

### 问题1：坐标系初始没有渲染
**现象**：程序启动时，即使坐标系复选框默认选中，坐标系也不显示，需要重新勾选才能看到。

**原因**：在`MapViewController.setGameManager()`方法中，只调用了`mapRenderer.render()`进行初始渲染，但没有应用UI选项的设置状态。

**解决方案**：在初始渲染前调用`updateDisplayOptions()`和`updateRenderLayers()`方法。

```java
// 修复前
mapRenderer.setGameMap(gameMap);
mapRenderer.render(); // 仅渲染，未应用UI选项

// 修复后  
mapRenderer.setGameMap(gameMap);
updateDisplayOptions(); // 应用坐标系等显示选项
updateRenderLayers();   // 应用图层选项
mapRenderer.render();   // 渲染
```

### 问题2：右键菜单位置不正确
**现象**：右键点击地块时，上下文菜单没有在鼠标位置显示，而是出现在错误的位置。

**原因**：`ContextMenu.show()`方法需要屏幕坐标，而传入的是Canvas的局部坐标。

**解决方案**：使用`localToScreen()`方法将Canvas局部坐标转换为屏幕坐标。

```java
// 修复前
contextMenu.show(mapCanvas, x, y); // 使用局部坐标

// 修复后
Point2D screenPoint = mapCanvas.localToScreen(x, y);
contextMenu.show(mapCanvas, screenPoint.getX(), screenPoint.getY()); // 使用屏幕坐标
```

## 修改的文件

- `src/main/java/com/zuo/town/ui/controller/MapViewController.java`
  - 修复了`setGameManager()`方法
  - 修复了`showContextMenu()`方法

## 验证方法

运行测试程序验证修复效果：
```bash
java -cp target/classes com.zuo.town.test.CoordinateAndMenuFixTest
```

预期结果：
1. 程序启动后立即能看到坐标系显示
2. 右键点击任意地块，菜单在鼠标位置附近正确显示

## 影响范围

此修复不会影响其他功能，只改善了用户体验：
- 提高了初始界面的完整性
- 改善了右键菜单的交互体验
- 保持了原有的所有功能特性