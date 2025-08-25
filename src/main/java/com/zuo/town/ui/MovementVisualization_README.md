# 移动任务可视化功能使用文档

## 功能概述

移动任务可视化功能为小镇模拟系统添加了实时显示角色移动过程的能力。当角色执行移动任务时，地图上会显示：

1. **箭头路径**：从起始位置到目标位置的蓝色箭头
2. **角色动画**：橙色圆圈表示角色当前位置，随时间在路径上移动
3. **进度显示**：显示移动任务的完成百分比
4. **位置标记**：绿色圆点表示起始位置，红色圆点表示目标位置

## 主要组件

### 1. RenderLayer.MOVEMENT
新增的渲染层，专门用于显示移动任务相关的图形元素。

### 2. MovingTask 增强功能
- `getProgress(GameTime currentTime)`: 获取移动任务当前进度（0.0-1.0）
- `getCurrentPosition(GameTime currentTime)`: 获取角色在移动路径上的当前精确位置
- `getStartCell()`, `getTargetCell()`, `getCharacterId()`: 获取任务相关信息

### 3. MapRenderer 新增方法
- `renderMovementTasks()`: 渲染所有活跃的移动任务
- `renderMovingCharacter()`: 渲染单个移动中的角色
- `drawArrow()`: 绘制路径箭头

## 使用方式

### 1. 启用移动任务显示层

```java
Set<RenderLayer> layers = EnumSet.of(
    RenderLayer.TERRAIN,
    RenderLayer.CHARACTER,
    RenderLayer.MOVEMENT  // 启用移动任务层
);
mapRenderer.setEnabledLayers(layers);
```

### 2. 创建移动任务

```java
// 获取起始和目标位置
IGameCell startCell = character.getCell();
IGameCell targetCell = gameMap.getGameCell(targetX, targetY);

// 计算移动时间
int distance = Math.abs(targetX - startCell.getX()) + Math.abs(targetY - startCell.getY());
int moveTime = distance * 60; // 每格1分钟

// 创建移动任务
MovingTask movingTask = new MovingTask(moveTime, gameTime, characterId, startCell, targetCell);

// 分配给角色
character.appendTask(movingTask);
```

### 3. 实时更新显示

移动任务的可视化会在每次调用 `mapRenderer.render()` 时自动更新，显示角色的当前位置和进度。

## 测试程序

运行 `MovementVisualizationTest` 类可以查看移动任务可视化的效果：

```bash
java com.zuo.town.test.MovementVisualizationTest
```

测试程序提供了：
- 渲染层控制开关
- 预设的移动目标按钮
- 实时状态显示
- 手动刷新功能

## 视觉效果说明

### 颜色编码
- **蓝色箭头**：移动路径（透明度0.7）
- **橙色圆圈**：移动中的角色（透明度0.8）
- **绿色圆点**：起始位置标记
- **红色圆点**：目标位置标记
- **黑色文字**：进度百分比

### 动画效果
角色位置根据任务进度在起始和目标位置之间进行线性插值，实现平滑的移动动画效果。

## 技术实现

### 时间计算
- 使用 `GameTime.getAllSecond()` 获取精确的时间戳
- 通过时间差计算任务进度比例
- 支持暂停、继续等游戏时间操作

### 位置插值
```java
double progress = getProgress(currentTime);
double currentX = startX + (targetX - startX) * progress;
double currentY = startY + (targetY - startY) * progress;
```

### 渲染优化
- 只在角色有移动任务时才进行相关渲染
- 使用透明度避免遮挡地形和建筑
- 箭头和标记使用合适的大小比例

## 扩展可能

1. **路径优化**：支持A*算法等智能路径规划
2. **移动速度**：不同地形影响移动速度
3. **多段路径**：支持经过多个中转点的复杂路径
4. **移动动画**：更丰富的角色移动动画效果
5. **交互功能**：点击移动路径查看详细信息

## 注意事项

1. 确保 GameManager 正确初始化
2. 移动任务需要有效的起始和目标位置
3. 渲染层需要正确启用才能看到效果
4. 游戏时间系统需要正常运行以实现动画效果