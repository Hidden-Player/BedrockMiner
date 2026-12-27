# ⛏️ BedrockMiner Continued — 免急迫 II 信标轻量破基岩模组（MC 1.21.x & 26.1 ~ 26.4）

![BedrockMiner Continued 实机封面](docs/media/cover.png)

> **无需急迫 II 信标 · 仅依赖 Fabric API · 无 TNT · 覆盖 MC 1.21.1 / 1.21.4 / 1.21.11 与 26.1 ~ 26.4 全主流版本**
>
> **Unofficial MIT continuation, multi-version port & multiplayer stability upgrade of [rockerle/BedrockMiner](https://github.com/rockerle/BedrockMiner) (originally stopped at MC 1.21) for Minecraft `1.21.1`, `1.21.4`, `1.21.11`, `26.1.x`, `26.2`, `26.3`, and `26.4.x` (Fabric).**

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.x%20%7C%2026.1--26.4-brightgreen)](#下载--downloads)
[![Loader](https://img.shields.io/badge/Loader-Fabric-blue)](#下载--downloads)
[![Java](https://img.shields.io/badge/Java-21%20%2F%2025-orange)](#从源码构建与实机测试--build--test)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](./LICENSE)

> [!CAUTION]
> **⚠️ 多人游戏使用规范与免责声明 / Multiplayer & Disclaimer（使用前必读）**
>
> 1. **联机使用须先征得服主同意**：本模组属于客户端自动化辅助工具，主要面向**单人存档**及**明确允许生电/破基岩机制的多人服务器**。在任何多人服务器（Multiplayer / Realms）中使用前，**请务必先征得服主或管理员同意**。
> 2. **服务器兼容性与延迟说明**：本模组不依赖急迫 II 信标，核心依赖原版无头活塞与效率 V 瞬挖阈值（`0.7F`）。`v2.4.0` 已针对多人服做了大量发包与同步优化，但在**高延迟（>120ms）/ 严重卡顿、启用了反作弊插件（Grim / Vulcan / NCP）**，或 **Paper / Purpur 关闭了 `allow-permanent-block-break-exploits`** 的服务器中，依然可能失败或被拦截。大型多人服重度大面积清基岩建议优先考虑下方推荐的急迫 II 经典模组。
> 3. **内置管理方块保护**：自 `v2.4.0` 起，模组内置了服务器保护黑名单，禁止将**屏障（Barrier）、命令方块系列、结构方块、结构空位、拼图方块**加入破除白名单。
> 4. **责任自负（MIT 无担保条款）**：本模组按 [MIT 协议](./LICENSE) 以“现状（AS IS）”提供，不附带任何担保；因未经授权在服务器使用或误操作造成的封禁与损失，由使用者自行承担责任。

---

## 🎯 定位说明与同类优秀模组推荐 / Related Mods

破基岩模组圈子里一直有多款非常优秀的开源项目，大家按自己的游玩场景选最顺手的即可：

| 模组仓库 | 协议 | 支持版本 | 是否需要急迫 II 信标 | 前置依赖 | 适合场景 |
| :--- | :---: | :--- | :---: | :--- | :--- |
| **[BedrockMiner Continued（本仓）](https://github.com/Hidden-Player/BedrockMiner)** | MIT | `1.21.1` / `1.21.4` / `1.21.11` / `26.1~26.4` | **不需要** | **仅 Fabric API** | 单人档 / 生电小服，不想背信标、想轻量随走随破 |
| **[LXYan2333/Fabric-Bedrock-Miner](https://github.com/LXYan2333/Fabric-Bedrock-Miner)** | GPL-3.0 | `1.16.5 ~ 26.4` | 需要 | Fabric API + `malilib` + Kotlin | **多人服重度施工 / 批量队列连破 / 老版本（1.16~1.20）**，经典老牌、高延迟下更稳 |
| **[bunnyi116/fabric-bedrock-miner](https://github.com/bunnyi116/fabric-bedrock-miner)** | GPL-3.0 | `1.19 ~ 26.3` | 需要 | Fabric API | **活跃维护的多人服破基岩模组**，功能成熟、配置丰富 |
| **[rockerle/BedrockMiner](https://github.com/rockerle/BedrockMiner)** | MIT | `1.20.6` / `1.21` | **不需要** | **仅 Fabric API** | 本项目原作者仓库（停更于 1.21） |

---

## 📦 全版本下载 / Downloads（v2.4.0）

前往右侧 **[Releases (v2.4.0)](../../releases/tag/v2.4.0)** 下载对应 Minecraft 版本的纯净 `.jar` 放入 `.minecraft/mods` 文件夹即可：

| Minecraft 版本 | 兼容范围 (`fabric.mod.json`) | 源码分支 | 成品文件名 | 运行环境 | 实机验证 |
| :--- | :--- | :---: | :--- | :--- | :---: |
| **26.4 / 26.4.1** | `~26.4` | `main` | `bedrockminer-2.4.0+mc26.4.jar` | Fabric Loader ≥ `0.18.4` · Fabric API · **Java 25** | ✅ 5/5 生存实机通过 |
| **26.3** | `~26.3` | `26.3` | `bedrockminer-2.4.0+mc26.3.jar` | Fabric Loader ≥ `0.18.4` · Fabric API · **Java 25** | ✅ 5/5 生存实机通过 |
| **26.2** | `~26.2` | `26.2` | `bedrockminer-2.4.0+mc26.2.jar` | Fabric Loader ≥ `0.18.4` · Fabric API · **Java 25** | ✅ 5/5 生存实机通过 |
| **26.1 / 26.1.1 / 26.1.2** | `~26.1` | `26.1` | `bedrockminer-2.4.0+mc26.1.jar` | Fabric Loader ≥ `0.18.4` · Fabric API · **Java 25** | ✅ 5/5 生存实机通过 |
| **1.21.11** | `>=1.21.11 <1.22` | `1.21.11` | `bedrockminer-2.4.0+mc1.21.11.jar` | Fabric Loader ≥ `0.16.10` · Fabric API · **Java 21** | ✅ 5/5 生存实机通过 |
| **1.21.4** | `~1.21.4` | `1.21.4` | `bedrockminer-2.4.0+mc1.21.4.jar` | Fabric Loader ≥ `0.16.10` · Fabric API · **Java 21** | ✅ 5/5 生存实机通过 |
| **1.21 / 1.21.1** | `>=1.21 <=1.21.1` | `1.21.1` | `bedrockminer-2.4.0+mc1.21.1.jar` | Fabric Loader ≥ `0.16.10` · Fabric API · **Java 21** | ✅ 实机启动 + Mixin 核验通过 |

---

## ✨ 核心特点 / Key Features

- ⛏️ **无需急迫 II 信标，仅依赖 Fabric API**：单凭一把 **效率 V（Efficiency V）** 的下界合金镐 / 钻石镐 / 金镐 + 2 个活塞 + 红石火把即可破除，不用架信标，也不用装 `malilib` 或 Kotlin。
- ⚡ **单点快捷破除，无 TNT 风险**：按 `B` 开启后左键轻点目标基岩，全自动完成「预备快捷栏 → 放活塞 → 垫脚（按需）→ 插红石火把 → 卡帧替换破除 → 自动清场回收活塞」，单人下约 **0.5~0.7 秒** 完成。
- 🧭 **全方向支持 + 主背包自动预备**：支持顶面、侧面（含粘性活塞）、底面（从下方破穿下界顶层）；悬空位优先寻找已有实心支撑面，无实心面时才合法依附邻块垫脚（史莱姆块/下界岩）并在破完后清理；支持物资放在主背包或分堆存放。
- 🧱 **自定义目标白名单 + 安全黑名单**：开启状态下右键点击末地传送门框架、强化深板岩、黑曜石等方块可加入/移出破除列表；服务器管理类方块（屏障、命令方块、结构方块等）默认禁止添加。

---

## 🎬 实机演示（MC 26.4 生存模式，无急迫信标）

![MC 26.4 生存模式实机演示](docs/media/demo.gif)

📺 **1280×720 MP4 实机演示视频**：[docs/media/demo.mp4](docs/media/demo.mp4)

| 破除前（按 `B` 开启模式） | 破除瞬间（活塞/火把弹出） | 破除后（基岩清除并自动清场） |
| :---: | :---: | :---: |
| ![破除前](docs/media/before.png) | ![破除瞬间](docs/media/action.png) | ![破除后](docs/media/after.png) |

---

## 🎮 使用方法 / How to Use

1. **准备物资**（放快捷栏或主背包均可，**不需要急迫 II 信标**）：
   - 一把 **效率 V（Efficiency V）** 的下界合金镐 / 钻石镐 / 金镐；
   - 至少 **2 个普通活塞**（也支持粘性活塞）；
   - **红石火把**；
   - 若目标周围悬空（如下界顶层），另备少量 **下界岩** 或 **史莱姆块** 用于垫脚。
2. **站稳地面**：破除瞬间请站在实心方块上（不要跳跃腾空或泡在水下，否则原版 5 倍挖掘减速会导致效率 V 无法瞬破活塞）。
3. **按 `B` 开启**（按键可在「控制 → 基岩挖掘机 (BedrockMiner)」自定义），快捷栏上方提示绿色 `Toggle bedrock miner on`。
4. **左键点击基岩**即可自动破除并清场；用完再按 `B` 关闭。
5. **扩展目标方块**：开启状态下手持工具**右键**末地传送门框架、强化深板岩、黑曜石等方块即可加入/移出目标列表。

---

## 🔧 更新日志 / Changelog

### v2.4.0（多版本全系列适配 + 多人服稳定性大修）
- **一次性覆盖 7 个主流版本**：新增 `1.21.1`（兼 `1.21`）、`1.21.4`、`1.21.11`（Java 21）以及 `26.1.x`、`26.2`（Java 25），同步升级 `26.3`、`26.4.x` 至 `v2.4.0`。
- **修复多人服放置坐标与非法悬空放置（AirPlace）**：所有 `BlockHitResult` 改为精确的方块表面法线坐标，不再指向方块中心；选点时优先寻找已有实心底面的火把位，需要垫脚时严格校验存在真实邻块，杜绝悬空空气放置被 Paper/反作弊拦截。
- **主背包物资前置预备（Pre-Staging）**：在放第一个活塞前一次性把效率 V 镐、活塞（含拆成 1+1 两堆的情况）、红石火把、垫脚方块整理到独立快捷栏槽位，彻底消除核心破除帧中发 `SWAP` 容器包导致的联机背包错乱。
- **状态机分帧确认 + 延长联机等待容错**：拆分 `WAITPISTON` / `PLACESUPPORT` / `WAITSUPPORT` 阶段避免同 Tick 连放被拒；活塞伸出超时由 `15 ticks` 放宽至 `40 ticks (2.0s)`；清场阶段等待服务端确认目标方块已消失（`3~14 ticks`），未破除时给出明确提示。
- **修复联机/晃鼠标时的水平朝向被覆盖**：在 `ClientTickEvents.END_CLIENT_TICK`（`LocalPlayer.sendPosition()` 之后）补发锁定朝向包，彻底避免玩家微动鼠标或 20-tick 同步包把服务端 `yHeadRot` 冲掉。
- **新增落地/水下检测与管理方块黑名单**：腾空或水下时友好提示站稳再破；禁止右键添加屏障、命令方块、结构方块、拼图方块到破除列表。

### v2.3.0
- 首次将 `rockerle/BedrockMiner` 迁移至 Minecraft 26.3 & 26.4（无混淆 API + Java 25），修复收尾时序坑、侧面水平朝向偏差与主背包换槽兼容。

---

## 🛠️ 从源码构建与实机测试 / Build & Test

各版本分别位于对应分支（`main` 为 `26.4`，其余为 `26.3` / `26.2` / `26.1` / `1.21.11` / `1.21.4` / `1.21.1`），构建环境需 **JDK 25**（`1.21.x` 分支会自动以 `release = 21` 编译并重映射为 Java 21 兼容产物）：

```bash
# 编译纯净正式版 JAR（输出至 build/libs/）
./gradlew build

# 启动真实 MC 生存单人世界，运行 5 项全方向破基岩与黑名单自动化实测（1.21.4+ & 26.x 支持）
./gradlew runClientGameTest
```

---

## 🙏 原作者致谢与开源协议 / Credits & License

- 本项目基于原作者 **rockerle** 的开源项目 **[rockerle/BedrockMiner](https://github.com/rockerle/BedrockMiner)**（停更于 MC `1.21`）进行多版本适配与多人服稳定性修复。
- 模组源码沿用原仓库的 **[MIT License](./LICENSE)**，保留原作者版权声明。
- 演示视频 `docs/media/demo.mp4` 中的游戏背景音乐为 Minecraft 官方唱片 **《Pigstep》**（作曲：Lena Raine），版权归 Mojang Studios / 原作者所有，不适用本项目 MIT 开源协议。
