# 王者万象棋自动游玩助手（原型）

一个 Android 原型项目：通过 **Shizuku（无线调试配对启动）** 获得 shell 级输入能力，
用 **MediaProjection 截屏 + ML Kit 中文 OCR** 读取游戏界面，再由策略状态机决定
买棋、刷新、升级、上阵等操作，并通过 `input tap / swipe` 模拟点击。

> ⚠️ **重要说明**
> - 本项目是学习/研究性质的原型，**不能保证第一名或第二名**。自走棋名次取决于
>   对手、发牌、版本平衡与临场决策，任何声称“包第一”的脚本都不可信。
> - 自动化游玩可能违反游戏用户协议，存在**账号处罚/封禁风险**。请自行评估，
>   建议只在小号或人机/休闲模式中测试，不要用于排位刷分。
> - 不同手机分辨率、游戏版本、UI 改版都会让坐标失效。首次使用必须按
>   [docs/calibration.md](docs/calibration.md) 做坐标校准。

## 架构

```
MediaProjection 截屏
        │
        ▼
OCR / 区域识别（金币、等级、回合、血量、商店棋子名）
        │
        ▼
GameState ──► DecisionEngine（经济策略 + 阵容评分）
        │            │
        │            ▼
        │      Action 列表（Buy / Refresh / LevelUp / Place / Lock …）
        ▼
Shizuku shell: input tap x y（带随机抖动与拟人延迟）
```

- `strategy/`：纯 Kotlin 策略层，无 Android 依赖，可单元测试。
  - `EconomyPolicy`：利息线、连胜/连败、梭哈时机（血量低时提前启动）。
  - `ShopScorer`：按阵容权重、已持有数量（凑二星/三星）、羁绊缺口给商店棋子打分。
  - `DecisionEngine`：每回合输出动作序列，先买高分棋子，再决定刷新/升级。
- `capture/`：MediaProjection 截屏与 OCR 区域裁剪。
- `input/`：Shizuku 权限检查与 shell 输入注入。
- `assets/comps.json`：阵容配置（可自行按版本强度修改）。
- `assets/layout_2400x1080.json`：以比例表示的点击坐标与 OCR 区域，需校准。

## 前置条件

1. Android 11+ 手机，已安装 [Shizuku](https://shizuku.rikka.app/)。
2. 按 [docs/shizuku-wireless.md](docs/shizuku-wireless.md) 用无线调试配对码启动 Shizuku。
3. 在 Shizuku 中授权本应用。
4. 首次运行授权截屏（MediaProjection）与悬浮窗（用于启停按钮）。

## 构建

用 Android Studio 打开本目录，或：

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest   # 策略层单元测试
```

> 仓库未附带 Gradle Wrapper 二进制文件时，请用 Android Studio 导入，
> 它会自动补齐 Wrapper；或在本机执行 `gradle wrapper` 生成。

## 使用流程（校准后）

1. 启动 Shizuku（无线调试配对，见 docs）。
2. 打开本应用，确认 Shizuku 状态为“已授权”。
3. 进入游戏万象棋对局界面，点悬浮窗“开始”。
4. 应用循环：截屏 → OCR → 决策 → 点击；点“停止”立即结束。
5. 结算界面被识别后自动停止本局，不会自动连开下一局（防沉迷与安全）。

## 策略要点（冲前二的思路，而非保证）

- 前期：保利息到 50 金，吃连胜/连败经济，不乱刷新。
- 中期：按 `comps.json` 锁定一套阵容，优先凑二星与核心羁绊。
- 血量 ≤ 35 或回合进入后期：提前梭哈刷新找二星核心，避免第八出局。
- 后期：升级补人口、补控制/坦克羁绊，留钱只在能提升战力时花。
- 阵容强度随版本变化，请定期更新 `assets/comps.json` 的权重。

## 目录

- `app/src/main/java/com/shengeng/wanxiangqi/` 应用源码
- `app/src/test/` 策略层测试
- `docs/` Shizuku 配对与坐标校准说明
- `tools/calibrate.py` 把截图坐标换算成比例坐标的小工具

## License

MIT
