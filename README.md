# ⛏️ BedrockMiner Continued — 极速破基岩与万物不可破坏方块模组（MC 26.3 / 26.4）

![BedrockMiner Continued MC 26.3 / 26.4 实机封面](docs/media/cover.png)

> **不到 1 秒瞬破 · 无需急迫 II 信标 · 零 TNT 风险 · 不止基岩，任何不可破坏方块通通一键破除！**
>
> **Unofficial MIT continuation & bugfix port of [rockerle/BedrockMiner](https://github.com/rockerle/BedrockMiner) (discontinued at MC 1.21) for Minecraft 26.3 & 26.4 (Fabric, Java 25) — No Haste II Beacon Required!**

[![Minecraft](https://img.shields.io/badge/Minecraft-26.3%20%7C%2026.4-brightgreen)](#下载--downloads)
[![Loader](https://img.shields.io/badge/Loader-Fabric%200.20.1%2B-blue)](#下载--downloads)
[![Java](https://img.shields.io/badge/Java-25-orange)](#从源码构建与实机测试--build--test)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](./LICENSE)

> [!CAUTION]
> **⚠️ 多人游戏使用规范与免责声明 / Multiplayer & Disclaimer（使用前必读）**
>
> 1. **联机使用须先征得服主同意**：本模组属于客户端自动化辅助工具，主要面向**单人存档**及**已明确允许此类生电/技术辅助模组的多人服务器**。在任何多人服务器（Multiplayer / Realms）中使用前，**请务必主动向服主或管理员说明并取得明确同意**，严格遵守服务器规则。
> 2. **反作弊与封禁风险**：未经允许在公共服务器或禁用自动化/破基岩机制的服务器中使用本模组，可能被判定为违规/作弊行为或触发反作弊插件（如 Grim、Vulcan、NCP 等）拦截与封禁；亦请勿在多人服破坏边界屏障、命令方块、结构方块等服务器管理保护设施。
> 3. **责任自负（MIT 无担保条款）**：本模组按 [MIT 协议](./LICENSE) 以“现状（AS IS）”开源提供，不附带任何明示或暗示的担保。**因未经授权在多人服务器使用本模组，或因误操作导致的账号封禁、存档/建筑损毁及其他一切损失与纠纷，均由使用者本人自行承担全部责任，原作者（rockerle）及适配维护者不承担任何责任。**
>
> *English Summary: This is a client-side automation utility intended for singleplayer worlds and technical/SMP servers where such mods are explicitly permitted. **Always ask the server owner/administrators for permission before using this mod on any multiplayer server.** Unauthorized use may violate server rules or trigger anti-cheat bans. Provided "AS IS" under the MIT License — the original author and maintainers assume zero liability for bans, griefing disputes, or world damage.*

---

## ✨ 核心亮点：为什么比传统破基岩方案更爽？ / Key Highlights

- ⚡ **极快速度，不到 1 秒瞬破**：按 `B` 开启后左键轻点目标方块，全自动完成「放活塞 → 插红石火把 → 精准卡帧替换破除 → 自动清场并回收活塞」，全程仅约 **9~12 Tick（约 0.5 秒）**，连破成排基岩毫不拖泥带水。
- ⛏️ **无需急迫 II 信标（No Haste II Beacon Needed）**：区别于同类模组（如必须背信标架急迫 II、且依赖 `malilib` + `Kotlin` 的方案），本模组**仅依赖 Fabric API**，精准利用原版挖掘发包机制，**单凭一把效率 V（Efficiency V）的下界合金镐 / 钻石镐 / 金镐即可瞬破活塞**，随走随破！
- 🧱 **不止破基岩，任何不可破坏方块通通一键秒破**：开启状态下，手持物品**右键点击任意方块**即可将其加入/移出破除白名单——不仅能破**基岩（Bedrock）**，像**末地传送门框架（End Portal Frame）、强化深板岩（Reinforced Deepslate）、下界传送门框、黑曜石**等任何常规手段无法挖掘或极难挖掘的方块，凡是游戏机制允许被无头活塞替换清除的方块，全都能同样**不到 1 秒一键破除**！
- 🛡️ **无 TNT、零炸毁风险**：全程纯无头活塞机制，不使用任何 TNT，在下界顶层、红石机器旁或主世界基岩层施工零误炸风险。
- 🧭 **全方向破除 + 自动垫脚 + 主背包自动换槽**：支持**顶面、侧面（含粘性活塞）、底面（从下往上破穿下界顶层）**；悬空位自动用史莱姆块/下界岩垫脚并在破完后自动清场；活塞、红石火把和垫脚方块塞在主背包（非快捷栏）也会自动调取，用完的活塞完整掉落可回收。
- 🧪 **真机实测验证**：在真实 **Minecraft 26.3 & 26.4 生存模式**单人世界中完成 5 项全方向自动化实机测试，全部 100% 通过。

---

## 🎬 实机演示视频与截图 / Live In-Game Demo (MC 26.4 Survival)

> 以下画面均直接录制于 **Minecraft 26.4 生存模式实机运行环境**（无急迫信标、仅效率 V 镐 + 活塞 + 红石火把 + 史莱姆块）：

![MC 26.4 生存模式实机演示：不到 1 秒瞬破地面与悬空基岩](docs/media/demo.gif)

📺 **观看 / 下载 1280×720 高清 MP4 实机演示视频（含配乐）**：[docs/media/demo.mp4](docs/media/demo.mp4)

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
| **5** | 自定义白名单（不止基岩）& `B` 键关闭保护 | 右键黑曜石加入白名单直接破除，按 `B` 关闭后左键基岩 | ✅ **通过**（支持扩展任意可破方块，关闭后零误触发） |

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
   - 至少 **2 个普通活塞**（也支持粘性活塞，使用粘性活塞时请确保目标方块背后没有可拉动方块）；
   - **红石火把**；
   - 若目标周围悬空（如下界顶层），另备少量 **史莱姆块** 或 **下界岩** 供自动垫脚。
2. **一键开启**：按 **`B`** 键（可在按键设置「基岩挖掘机 (BedrockMiner)」中自定义），快捷栏上方亮出绿色 **`Toggle bedrock miner on`**。
3. **左键瞬破基岩**：**左键点击**目标基岩即可在不到 1 秒内全自动破除并清场，用完后再次按 **`B`** 键关闭。
4. **破除基岩以外的任意不可破坏方块**：开启状态下，手持任意物品**右键点击**想破的方块（如末地传送门框架、强化深板岩、黑曜石等），聊天栏提示 `Added ... to target block list` 后即可像破基岩一样左键一键瞬破；再次右键可移出列表。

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
