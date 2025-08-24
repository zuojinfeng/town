# JavaFX 地形渲染系统使用说明

## 📋 系统概述

本系统使用JavaFX实现了一个多层次的地形渲染引擎，支持地形、建筑、角色的分层显示。

## 🎨 地形颜色配置

- **草地** (GRASSLAND): 浅绿色 - 基础地形
- **森林** (FOREST): 深绿色 - 每秒自动生成1个木头资源
- **水地** (WETLAND): 浅蓝色 - 水资源区域
- **山地** (HIGHLAND): 暗黄色 - 石头资源区域

## 🏗️ 系统架构

### 核心组件

1. **TerrainColorConfig** - 地形颜色配置管理
2. **MapRenderer** - 地图渲染引擎
3. **MapViewController** - UI控制器
4. **RenderLayer** - 渲染层管理

### 渲染层次 (从底到顶)

1. **地形层** (TERRAIN) - 显示地形背景色和资源数量
2. **建筑层** (BUILDING) - 显示建筑物 (棕色圆圈)
3. **角色层** (CHARACTER) - 显示角色 (半透明红色圆圈)

## 🚀 启动方式

### 方式一：使用Maven命令

```bash
mvn javafx:run
```

### 方式二：运行主类

```bash
java -cp target/classes com.zuo.town.ui.TownGuiApplication
```

### 方式三：运行演示程序

```bash
java -cp target/classes com.zuo.town.ui.demo.TerrainRenderDemo
```

## 🎮 功能特性

### 图层控制
- ✅ 地形：显示/隐藏地形背景
- ✅ 建筑：显示/隐藏建筑物
- ✅ 人物：显示/隐藏角色（支持透明度，保证可以看到下层）

### 显示选项 (NEW!)
- 🗺️ 坐标系：显示/隐藏XY坐标网格和数字标识
- 📊 资源数量：显示/隐藏每个地块的资源数量

### 实时更新
- 🔄 每秒自动刷新地图显示
- 📊 实时显示游戏时间和状态
- 📈 资源数量实时更新（森林地块会增长）

### 交互功能
- 🖱️ 地图支持滚动查看
- ☑️ 复选框控制图层显示
- 📱 窗口大小自适应

## 📐 技术参数

- **格子大小**: 40x40像素 (已优化增大)
- **默认地图**: 50x50格子
- **刷新频率**: 1秒/次
- **角色透明度**: 70% (保证可以看到地形建筑)
- **坐标显示**: 每5格显示一次坐标标识
- **网格线**: 每5格显示一条辅助线

## 🔧 自定义配置

### 修改地形颜色

在 `TerrainColorConfig.java` 中修改颜色配置：

```java
TERRAIN_COLORS.put(TerrainEnum.GRASSLAND, Color.LIGHTGREEN);
```

### 调整格子大小

在 `MapRenderer.java` 中修改：

```java
private static final int CELL_SIZE = 40; // 修改此值 (当前为40像素)
```

### 修改刷新频率

在 `MapViewController.java` 中修改定时器间隔：

```java
}, 1000, 1000); // 第二个参数是刷新间隔(毫秒)
```

## 🐛 故障排除

### 常见问题

1. **JavaFX模块未找到**
   - 确保JDK版本为21且包含JavaFX模块
   - 或使用Maven配置的JavaFX依赖

2. **地图不显示**
   - 检查GameManager是否正确初始化
   - 确认地图数据不为空

3. **渲染性能问题**
   - 减小地图大小
   - 降低刷新频率
   - 关闭不需要的渲染层

## 📋 待扩展功能

- [ ] 建筑物实际数据渲染
- [ ] 角色实际位置显示
- [ ] 鼠标点击交互
- [ ] 地图缩放功能
- [ ] 小地图导航
- [ ] 导出地图图片

## 🔗 相关文件

- `com.zuo.town.ui.TownGuiApplication` - 主应用程序
- `com.zuo.town.ui.demo.TerrainRenderDemo` - 演示程序
- `com.zuo.town.ui.config.TerrainColorConfig` - 颜色配置
- `com.zuo.town.ui.renderer.MapRenderer` - 渲染引擎
- `com.zuo.town.ui.controller.MapViewController` - UI控制器