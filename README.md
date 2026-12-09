# ⛏️ BedrockMiner — 极速无 TNT 破基岩模组（MC 26.3 / 26.4）

> **无需急迫 II 信标 · 仅需效率 V 镐 · 不到 1 秒瞬破基岩 · 无 TNT 零炸毁风险**
>
> **Blazing-fast, TNT-less Bedrock breaking for Minecraft 26.3 & 26.4 (Fabric) — No Haste II Beacon Required!**

[![Minecraft](https://img.shields.io/badge/Minecraft-26.3%20%7C%2026.4-brightgreen)](#下载--downloads)
[![Loader](https://img.shields.io/badge/Loader-Fabric%200.20.1%2B-blue)](#下载--downloads)
[![Java](https://img.shields.io/badge/Java-25-orange)](#从源码构建与实机测试--build--test)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](./LICENSE)

---

## ✨ 为什么选它？核心亮点 / Key Highlights

- ⚡ **极快速度，不到 1 秒瞬破基岩**：按 `B` 开启后左键轻点目标基岩，全自动完成「放活塞 → 插红石火把 → 精准卡帧替换破基岩 → 自动清理并回收活塞」，全程仅需约 **9~12 Tick（约 0.5 秒）**，指哪破哪、毫不拖泥带水。
- ⛏️ **无需急迫 II 信标（No Haste II Beacon Needed）**：区别于必须背着信标满世界架急迫 II 的繁琐破基岩方案，本模组精准利用原版挖掘发包机制，**单凭一把效率 V（Efficiency V）的下界合金镐 / 钻石镐 / 金镐即可瞬破活塞**，真正做到随走随破！
- 🛡️ **无 TNT、零炸毁风险**：全程纯活塞无头机制，不使用任何 TNT，在下界顶层、红石机器旁、主世界基岩层作业完全不用担心炸毁建筑或误伤自己。
- 🧭 **全方向破除 + 自动垫脚 + 背包自动换槽**：支持**顶面、侧面（含粘性活塞）、底面（从下往上破穿下界顶层）**；遇到悬空位自动用史莱姆块/下界岩垫脚并在破完后自动清场；活塞、火把、垫脚方块放在主背包（非快捷栏）也会自动调取，用完的活塞自动掉落回收。
- 🧪 **真机实测验证**：在真实 **Minecraft 26.3 & 26.4 生存模式**单人世界中完成 5 项全方向自动化实机测试，全部 100% 通过。

---

## 🎬 实机演示视频与截图 / Live In-Game Demo (MC 26.4 Survival)

> 以下画面均直接录制于 **Minecraft 26.4 生存模式实机运行环境**（无急迫信标、仅效率 V 镐 + 活塞 + 红石火把 + 史莱姆块）：

![MC 26.4 生存模式实机演示：不到 1 秒瞬破地面与悬空基岩](docs/media/demo.gif)

📺 **观看 / 下载 1280×720 高清 MP4 实机演示视频**：[docs/media/demo.mp4](docs/media/demo.mp4)

### 实机三连拍对比（MC 26.4 生存模式）

| 破除前（按 `B` 开启模式） | 瞬破瞬间（不到 0.5 秒，活塞/火把弹出） | 破除后（基岩变空洞，零残余） |
| :---: | :---: | :---: |
| ![破除前](docs/media/before.png) | ![瞬破瞬间](docs/media/action.png) | ![破除后](docs/media/after.png) |

### 5 项全方向实机测试结果（26.3 & 26.4 双版本均通过）

| 序号 | 实测场景 | 装备与条件 | 服务端实测结果 |
| :---: | :--- | :--- | :---: |
| **1** | 地面基岩（顶面左键） | 效率 V 下界合金镐 + 快捷栏普通活塞 + 红石火把 | ✅ **通过**（约 0.5 秒破成空气，残余自动清理） |
| **2** | 悬空 / 下界顶层基岩（需垫脚） | 效率 V 钻石镐 + **物资放在主背包** + 史莱姆块垫脚 | ✅ **通过**（自动换槽、自动垫脚、破除并清场） |
| **3** | 侧面破基岩（水平方向） | 效率 V 下界合金镐 + **粘性活塞** + 下界岩 | ✅ **通过**（水平视角提前同步，侧面一次破穿） |
| **4** | 头顶 / 底面破基岩（下界顶层下方视角） | 效率 V 下界合金镐 + 普通活塞 + 史莱姆块 | ✅ **通过**（从下方直接破穿头顶基岩） |
| **5** | 白名单增删 & `B` 键关闭保护 | 右键黑曜石增删目标列表，按 `B` 关闭后左键基岩 | ✅ **通过**（关闭后不再误触发） |

---

## 📦 下载 / Downloads

直接前往右侧 **[Releases](../../releases)** 页面下载对应 Minecraft 版本的纯净 `.jar` 放入 `.minecraft/mods` 文件夹即可：

| Minecraft 版本 | 源码分支 | 成品文件名 | 运行依赖 |
| :--- | :--- | :--- | :--- |
| **26.4**（最新正式版） | `main` | `bedrockminer-2.3.0+mc26.4.jar` | Fabric Loader ≥ `0.20.1`、Fabric API（26.4 版）、Java 25 |
| **26.3** | `26.3` | `bedrockminer-2.3.0+mc26.3.jar` | Fabric Loader ≥ `0.20.1`、Fabric API（26.3 版）、Java 25 |

---

## 🎮 使用方法 / How to Use

1. **准备物资**（放快捷栏或主背包均可，**不需要急迫 II 信标**）：
   - 一把 **效率 V（Efficiency V）** 的下界合金镐 / 钻石镐 / 金镐；
   - 至少 **2 个普通活塞**（也支持粘性活塞，使用粘性活塞时请确保基岩背后没有可拉动方块）；
   - **红石火把**；
   - 若基岩周围悬空（如下界顶层），另备少量 **史莱姆块** 或 **下界岩** 供自动垫脚。
2. **一键开启**：按 **`B`** 键（可在按键设置「基岩挖掘机 (BedrockMiner)」中自定义），快捷栏上方亮出绿色 **`Toggle bedrock miner on`**。
3. **左键瞬破**：**左键点击**目标基岩即可在不到 1 秒内全自动破除并清场，用完后再次按 **`B`** 键关闭。
4. **自定义目标方块（可选）**：开启状态下，手持物品**右键点击**任意方块可将其加入或移出破除白名单（默认仅包含基岩 `minecraft:bedrock`）。

---

## 🔧 v2.3.0 适配与修复清单 / Changelog

- **全面升级至 Minecraft 26.3 & 26.4**：迁移至 MC 26.x 官方无混淆 API、`KeyMapping.Category`、`InputConstants.Type.KEYBOARD`、`ServerboundMovePlayerPacket.Rot` 与 Java 25，新增中英文按键本地化。
- **修复原版收尾时序坑**：将第二个活塞的清理延后 2 Tick，避免同帧误拆导致服务端缩回事件被跳过，大幅提升破基岩一次成功率。
- **修复侧面破基岩水平朝向偏差**：针对服务端 `LivingEntity.yHeadRot` 延迟 1 Tick 同步的问题，提前发送水平朝向数据包，彻底修复侧面破基岩朝向错误。
- **修复主背包自动换槽 & 跨维度防护**：使用 MC 26.x 原生 `ContainerInput.SWAP` 替代已移除的 `pickFromInventory`，并修复切换下界维度后的状态机刷新与效率 V 镐校验 Bug。

---

## 🛠️ 从源码构建与实机测试 / Build & Test

需要 **JDK 25**：

```bash
# 编译纯净正式版 JAR（输出至 build/libs/，不含测试代码）
./gradlew build

# 启动真实 MC 生存单人世界，运行 5 项全方向破基岩自动化实测
./gradlew runClientGameTest
```

---

## 🙏 原作者致谢与开源协议 / Credits & License

- 本项目基于原作者 **rockerle** 的开源项目 **[rockerle/BedrockMiner](https://github.com/rockerle/BedrockMiner)**（停更于 MC `1.21`）进行二次适配与修复。
- 模组源码沿用原仓库的 **[MIT License](./LICENSE)**，保留原作者版权声明。
- 演示视频 `docs/media/demo.mp4` 中使用的游戏背景音乐为 Minecraft 官方唱片 **《Pigstep》**（作曲：Lena Raine），版权归 Mojang Studios / 原作者所有，仅作为 Minecraft 游戏实机演示配乐，不适用本项目 MIT 开源协议。
