# 宠物岛马戏团 · Pet Island Circus

一个用 Java 17+ 编写的宠物岛经营与马戏团表演小游戏。项目从《异常处理实验：宠物岛的表演》扩展而来，包含完整的领域模型、服务层、控制台界面、Swing 图形界面、存档系统和 16 张统一风格的插画素材。

- 20 只宠物、14 个物种、10 天赛季
- 单人表演、合作表演、喂食、训练、结束一天结算
- 控制台与 Swing 双入口，共用同一套业务层
- 明暗双主题、暖米白与炭灰配色、自绘扁平组件
- 纯 JDK 文本存档，读档失败不会污染当前游戏状态
- 纯 JDK 构建脚本与 GitHub Actions 三端发行包

## 截图与素材

- `assets/icon.png`：512 × 512 应用图标
- `assets/banner.png`：1200 × 240 顶部横幅
- `assets/pets/*.png`：14 张 256 × 256 物种头像

素材使用 Google Flow 生成，统一为极简扁平编辑插画风：暖米白背景、鼠尾草绿与柔和金色点缀、无文字、无水印。

## 架构

```text
视图层
├─ 控制台视图 / 输入工具
└─ Swing游戏界面 / 主题配色 / 扁平按钮 / 主题卡片 / 胶囊标签 / 圆角头像

控制层
├─ 游戏控制器（控制台命令）
└─ 命令试验台（Swing 命令面板）

服务层
├─ 游戏状态
├─ 表演服务
├─ 经营服务
└─ 存档服务

领域层
├─ 宠物
│  ├─ 哺乳动物
│  ├─ 鸟
│  └─ 爬行动物
├─ 马戏团专属 / 表演结果
├─ 宠物名录
└─ 宠物岛数据
```

领域层不依赖 UI；`表演服务`、`经营服务`、`存档服务` 不依赖控制台或 Swing。控制台与图形界面共享同一套服务规则和存档格式。

## 异常体系

| 异常 | 类型 | 场景 |
|---|---|---|
| `退出游戏异常` | 受检 `Exception` | 控制台 `F`、窗口关闭、赛季结束 |
| `宠物岛异常` | 非受检基类 | 统一业务异常入口 |
| `未知指令异常` | 业务异常 | 字母序号不存在 |
| `宠物编号越界异常` | 业务异常 | 编号不存在或超出范围 |
| `宠物无表演能力异常` | 业务异常 | 未实现 `马戏团专属` 的动物被安排表演 |
| `自我合作异常` | 业务异常 | 同一只宠物与自己合作 |
| `体力不足异常` | 玩法异常 | 体力求值不满足表演条件 |
| `行动点不足异常` | 玩法异常 | 当日行动点不足 |
| `资金不足异常` | 玩法异常 | 资金不足 |
| `宠物名称重复异常` | 业务异常 | 注册时宠物名称重复 |
| `存档损坏异常` | 业务异常 | 存档格式、字段或数值被篡改 |
| `InputMismatchException` | JDK 内置 | 编号不是整数；输入工具就地清缓冲 |
| `IOException` | JDK 内置 | 存档不存在、不可写或读取失败 |

表演服务严格执行“先校验、后结算”：行动点 → 编号存在 → 实现接口 → 非同一只 → 双方体力，全部通过后才扣行动点、体力并增加魅力。读档先解析并校验完整快照，校验通过后才覆盖内存状态。

## 运行方式

### Eclipse

分别运行：

- `Main`：控制台版
- `SwingMain`：Swing 图形版

默认包位于 `src/Day16_Shiyan`。资源从 `assets/` 读取，Eclipse 工作目录默认为项目根目录即可。

### 命令行

```bash
# 控制台版
java -cp bin Main

# Swing 版
java -cp bin SwingMain
```

### 构建通用可执行 JAR

在 `code/yj28` 目录执行：

```bash
java BuildTool.java
```

产物：

```text
dist/PetIslandCircus-universal.jar
```

运行：

```bash
# 图形界面
java -jar dist/PetIslandCircus-universal.jar

# 控制台模式
java -jar dist/PetIslandCircus-universal.jar --cli
```

JAR 内已包含 `/assets/...` 全部插画资源。

### 发行版

GitHub Release 提供：

- `PetIslandCircus-universal.jar`
- `PetIslandCircus-windows-x64.zip`
- `PetIslandCircus-macos-arm64.dmg`
- `PetIslandCircus-linux-x64.tar.gz`

原生包由 JDK 21 的 `jpackage` 生成，自带精简运行库，无需另装 JDK。

## 存档

存档文件默认位于当前工作目录：

```text
宠物岛存档.txt
```

控制台使用 `J` 存档、`K` 读档；Swing 顶部提供「存档」「读档」按钮。存档格式为 UTF-8 文本，包含天数、行动点、资金、观众人气、当日表演次数及 20 只宠物的编号、魅力值和体力。

## 构建与发布

- `BuildTool.java`：纯 JDK 编译、打包通用 JAR，并把 `assets/**` 写入 JAR。
- `SelfCheck.java`：无头回归自检，覆盖 20 只宠物、16 个资源、6 类实验异常、玩法异常和存档恢复。
- `.github/workflows/release.yml`：推送 `v*` 标签或手动触发，构建通用 JAR 与 Windows/macOS/Linux 发行包，并自动创建/更新 GitHub Release。

```bash
git tag v1.0.0
git push origin v1.0.0
```

## 目录

```text
code/yj28/
├─ BuildTool.java
├─ SelfCheck.java
├─ assets/
│  ├─ icon.png
│  ├─ banner.png
│  └─ pets/
├─ src/Day16_Shiyan/
├─ .github/workflows/release.yml
├─ README.md
└─ .gitignore
```
