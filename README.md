# Virtual Tape Measure · 虚拟卷尺

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-388E3C)
![Fabric client](https://img.shields.io/badge/Fabric-Client%20only-655B50)
![Java 21](https://img.shields.io/badge/Java-21-E76F00)
[![MIT License](https://img.shields.io/badge/License-MIT-blue)](LICENSE)
[![Build](https://github.com/ctxsss/virtual_ruler/actions/workflows/build.yml/badge.svg?branch=master)](https://github.com/ctxsss/virtual_ruler/actions/workflows/build.yml)
[![Downloads](https://img.shields.io/github/downloads/ctxsss/virtual_ruler/total)](https://github.com/ctxsss/virtual_ruler/releases)
[![Stars](https://img.shields.io/github/stars/ctxsss/virtual_ruler)](https://github.com/ctxsss/virtual_ruler/stargazers)

[Download / 下载](https://github.com/ctxsss/virtual_ruler/releases/latest) · [English](#english) · [简体中文](#简体中文)

## English

Virtual Tape Measure is a client-side Fabric mod for Minecraft **1.21.1**. Pick two blocks to see the size of your build, the straight-line distance between them, and the exact midpoint. The measurements appear above your hotbar, and a gold marker shows where to center a doorway, roof, or window.

### How to measure

1. Press **M** to turn on measuring mode.
2. Right-click a block to set the green starting point. Aim at another block to preview the measurement in light blue. For longer spans, walk to the other end of your build.
3. Right-click again to lock the blue endpoint. The line and midpoint stay visible through walls.
4. Right-click a third time to start a new measurement, or press **Backspace** to clear both points.

Press **M** again to clear the measurement and resume normal block interactions. You can rebind both keys under **Options → Controls → Key Binds → Virtual Tape Measure**.

### Reading the result

For a wall running from `(0, 64, 0)` to `(7, 64, 0)`, the action bar shows

> Size: 8×1×1 | Distance: 7.0m | Midpoint: (3.5, 64, 0)

The wall is **8 blocks wide** because size counts both endpoints along each axis (X × Y × Z). The block centers are **7 meters apart**. The midpoint at X = 3.5 falls between blocks 3 and 4, so a two-block doorway fits symmetrically.

### Installation

Use Java 21, Fabric Loader 0.20.1 or later, and Fabric API 0.116.19+1.21.1 for Minecraft 1.21.1. Place Fabric API and **`virtual_ruler-1.0.0.jar`** in your client's `mods` folder. The server needs no installation.

**Skip `-sources.jar`.** It contains Java source files and cannot run as a mod.

### Build from source

With `JAVA_HOME` pointing to JDK 21, run `.\gradlew.bat build` on Windows or `./gradlew build` on Linux or macOS. The build runs the measurement checks and writes the JARs to `build/libs/`.

### License

Virtual Tape Measure is released under the [MIT License](LICENSE).

## 简体中文

Minecraft **1.21.1** 专用。使用 Java 21、Fabric Loader 0.20.1 和 Fabric API 0.116.19+1.21.1。仅在客户端 mods 目录放入 Fabric API 和 virtual_ruler-1.0.0.jar。服务器无需安装。没有自定义物品、方块、界面或网络频道。

## 使用

- M 开启或关闭。关闭会清除点位。Backspace 清空点位，保留模式。两个按键都可在控制设置的“虚拟卷尺”分类中修改。
- 右键方块选 A（绿色），移动准星预览 B（浅青色），再次右键锁定 B（青色）。第三次右键开始下一次测量。金色小框标出两方块中心的连线中点，可透过墙体查看。
- 选点沿用原版交互距离。可以选定 A 后走到远处再选 B。测距期间对着空气使用物品或对实体互动仍遵循原版行为。
- 尺寸按 X、Y、Z 顺序含首尾两格。距离取方块中心间的直线距离。中点显示方块坐标的平均值。例如 (0, 64, 0) 到 (7, 64, 0) 显示 8×1×1、7.0m、(3.5, 64, 0)。
- 切换维度时清空坐标，断开连接时同时关闭模式。

![测距示例](docs/measurement.svg)

## 项目结构

源码位于 src/main/java/com/ctxsss/virtual_ruler/。

| 文件 | 职责 |
| --- | --- |
| VirtualTapeMeasureClient.java | 客户端事件、主手选点、准星预览、世界变化和断线清理 |
| MeasureState.java | A/B 状态机、跨度、距离和中点 |
| MeasureControls.java | 按键与 ActionBar 文本缓存 |
| MeasureRenderer.java | LAST 阶段绘制线框、中心连线与中点，恢复渲染状态 |
| mixin/InteractionMixin.java | 拦截 Fabric 在 SUCCESS 后准备发送的本次选点包 |

src/main/resources/ 下的 fabric.mod.json 声明客户端入口和版本，virtual_ruler.mixins.json 注册客户端 Mixin，assets/virtual_ruler/lang/ 提供 zh_cn.json 和 en_us.json。

## 构建

设置 JAVA_HOME 指向 JDK 21，在项目根目录运行 Windows 命令 `.\gradlew.bat build`。产物位于 build/libs/，安装时不要使用 sources 包。版本在 gradle.properties 中维护，映射为 Yarn 1.21.1+build.3。

Loom 固定为 1.17.4，Gradle Wrapper 为 9.9.4。构建时自动运行 src/verification 下的 MeasureCheck，也可使用 `.\gradlew.bat measureCheck` 单独验证选点循环、负坐标、大坐标和同格测量。

## 游戏内验收

空手及手持方块分别右键箱子和门，确认选点时不会打开或放置。长按检查只选一次。锁定后移开准星检查结果保留，切维度检查旧线框消失。关闭模式后检查方块交互恢复。

## 许可证

虚拟卷尺采用 [MIT 许可证](LICENSE)。
