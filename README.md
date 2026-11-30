# ComposeIztro

基于 [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform) 的跨平台**紫微斗数**排盘与渲染引擎，支持 Android、iOS、Desktop (JVM)、Web (Wasm) 四个平台。

## 功能特性

### 紫微斗数核心引擎

- **排盘算法**：支持「通行版」和「中州派」两种排盘算法
- **三盘支持**：天盘、地盘、人盘
- **星曜系统**：14 主星、14 辅星、杂曜、长生十二神、博士十二神、四化飞星
- **宫位系统**：命宫、兄弟、夫妻、子女、财帛、疾厄、迁移、交友、官禄、田宅、福德、父母
- **运限系统**：大限、童限、流年、流月、流日、流时
- **日历转换**：公历 ↔ 农历互转，天干地支
- **五行局**：水二局、木三局、金四局、土五局、火六局

### 跨平台 UI

- 12 宫位网格布局（标准命盘格式）
- 星曜颜色区分、四化标记、自化高亮
- 宫位焦点/悬浮高亮，三方四正指示线
- 中央信息面板（姓名、日期、四柱、运限控制）
- 多语言：简体中文、繁体中文、英文、日文、韩文、越南文

## 使用方式

### 核心引擎 (`iztro-core`)

`iztro-core` 是一个纯 Kotlin Multiplatform 库，可独立使用，不依赖 UI 层。

#### 通过公历排盘

```kotlin
import zhiqiu.iztro.astro.bySolar

val astrolabe = bySolar(
    solarDate = "2000-8-16",
    timeIndex = 2,       // 时辰索引 0-12
    gender = "女",
)

// 获取命盘基本信息
println(astrolabe.soul)                    // 命主
println(astrolabe.body)                    // 身主
println(astrolabe.zodiac)                  // 生肖
println(astrolabe.sign)                    // 星座
println(astrolabe.fiveElementsClass)       // 五行局
println(astrolabe.chineseDate)             // 干支纪年

// 遍历十二宫
astrolabe.palaces.forEach { palace ->
    println("${palace.name} (${palace.heavenlyStem}${palace.earthlyBranch})")
    palace.majorStars.forEach { star ->
        println("  ${star.name} ${star.brightness ?: ""} ${star.mutagen ?: ""}")
    }
}
```

#### 通过农历排盘

```kotlin
import zhiqiu.iztro.astro.byLunar

val astrolabe = byLunar(
    lunarDateStr = "2000-7-17",
    timeIndex = 2,
    gender = "男",
    isLeapMonth = false,
)
```

#### 运限查询

```kotlin
import zhiqiu.iztro.astro.horoscope

val horoscope = astrolabe.horoscope(targetSolarDate = "2025-8-28")

// 大限
println("大限: ${horoscope.decadal.heavenlyStem}${horoscope.decadal.earthlyBranch}")
println("年龄: ${horoscope.decadal.range}")

// 流年
println("流年: ${horoscope.yearly.heavenlyStem}${horoscope.yearly.earthlyBranch}")

// 流月
println("流月: ${horoscope.monthly.heavenlyStem}${horoscope.monthly.earthlyBranch}")
```

#### 配置选项

```kotlin
import zhiqiu.iztro.astro.Config
import zhiqiu.iztro.astro.config

// 设置全局配置
config(Config(
    yearDivide = "exact",       // "normal" 立春分界 | "exact" 农历正月初一分界
    horoscopeDivide = "exact",  // "normal" 月序分界 | "exact" 节气分界
    algorithm = "zhongzhou",    // "default" 通行版 | "zhongzhou" 中州派
))
```

#### 工具函数

```kotlin
import zhiqiu.iztro.astro.getZodiacBySolarDate
import zhiqiu.iztro.astro.getSignBySolarDate
import zhiqiu.iztro.astro.getMajorStarBySolarDate

getZodiacBySolarDate("2000-8-16")     // "龙"
getSignBySolarDate("2000-8-16")       // "狮子座"
getMajorStarBySolarDate("2000-8-16", 2) // 命宫主星
```

### 跨平台 UI (`shared`)

`shared` 模块提供开箱即用的 Compose 命盘组件，直接集成到任意 Compose Multiplatform 项目中。

#### 基本用法

```kotlin
import zhiqiu.iztro.ui.Iztrolabe

@Composable
fun MyApp() {
    Iztrolabe(
        birthday = "2000-8-16",
        birthTime = 2,
        gender = "女",
        name = "示例",
    )
}
```

#### 完整参数

```kotlin
@Composable
fun MyApp() {
    Iztrolabe(
        birthday = "2000-8-16",
        birthTime = 2,                    // 时辰索引 0-12
        gender = "女",
        birthdayType = "solar",           // "solar" 公历 | "lunar" 农历
        isLeapMonth = false,              // 农历闰月标记
        fixLeap = true,                   // 闰月修复
        lang = "zh-CN",                   // zh-CN / zh-TW / en-US / ja-JP / ko-KR / vi-VN
        name = "示例",
        astroType = "heaven",             // "heaven" 天盘 | "earth" 地盘 | "human" 人盘
        horoscopeDate = "2025-8-28",      // 运限目标日期
        horoscopeHour = 0,                // 运限时辰
        centerPalaceAlign = false,        // 中央面板对齐方式
    )
}
```

#### 白天 / 黑夜模式

盘面色模式由 `IztroColorMode.Light` / `IztroColorMode.Dark` 控制，支持两种方式：

```kotlin
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import zhiqiu.iztro.ui.IztroColorMode
import zhiqiu.iztro.ui.Iztrolabe

@Composable
fun MyApp() {
    var mode by remember { mutableStateOf(IztroColorMode.Light) }

    Iztrolabe(
        birthday = "2000-8-16",
        birthTime = 2,
        gender = "女",
        // 非 null = 受控模式：宿主持有色模式状态
        colorMode = mode,
        onColorModeChange = { mode = it },
    )
}
```

- `colorMode = null`（默认）：盘面内部自管色模式，`onColorModeChange` 仍可监听变化。
- `colorMode` 非 null：完全由宿主控制，盘面不会自己改状态。
- 需要整体替换日/夜色板时用 `themeConfig`：

```kotlin
import androidx.compose.ui.graphics.Color
import zhiqiu.iztro.ui.IztroColors
import zhiqiu.iztro.ui.IztroThemeConfig

val themeConfig = IztroThemeConfig.Default.copy(
    lightTheme = IztroColors.Light.copy(boardBg = Color(0xFFF7F4ED)),
    darkTheme = IztroColors.Dark.copy(boardBg = Color(0xFF121212)),
)

Iztrolabe(/* ... */, themeConfig = themeConfig)
```

宿主已有全局主题时，把全局色模式映射进来即可，例如：

```kotlin
val iztroMode = if (destinyColorMode == DestinyColorMode.Dark) {
    IztroColorMode.Dark
} else {
    IztroColorMode.Light
}

Iztrolabe(
    /* ... */
    colorMode = iztroMode,
    onColorModeChange = { mode ->
        onColorModeChange(
            if (mode == IztroColorMode.Dark) DestinyColorMode.Dark
            else DestinyColorMode.Light
        )
    },
)
```

#### 盘制（安星算法 + 天/地/人盘）

盘制由 `options.algorithm` 和 `astroType` 两个参数决定：

```kotlin
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import zhiqiu.iztro.IztroConfig
import zhiqiu.iztro.ui.Iztrolabe

@Composable
fun MyApp() {
    var algorithm by remember { mutableStateOf("default") }
    var astroType by remember { mutableStateOf("heaven") }

    Iztrolabe(
        birthday = "2000-8-16",
        birthTime = 2,
        gender = "女",
        options = IztroConfig(algorithm = algorithm),
        astroType = astroType,
    )
}
```

- `algorithm`：`"default"` 通行版、`"zhongzhou"` 中州派。
- `astroType`：`"heaven"` 天盘、`"earth"` 地盘、`"human"` 人盘。
- 通行版只有天盘：`algorithm = "default"` 时组件会忽略 `astroType`，固定按 `"heaven"` 排盘；切到中州派后地盘/人盘设置才生效。
- 改用 `IztrolabeProps` 时字段相同：`options = IztroConfig(algorithm = ...)`、`astroType = ...`。
- 切换盘制只需修改宿主状态；组件会重新排盘。Destiny App 的切换入口在盘面页顶部设置按钮，中宫 chip 只展示当前盘制，不承载点击操作。

#### 使用 Props 对象

```kotlin
import zhiqiu.iztro.IztrolabeProps

@Composable
fun MyApp() {
    val props = IztrolabeProps(
        birthday = "2000-8-16",
        birthTime = 2,
        gender = "女",
        name = "示例",
        lang = "zh-CN",
        options = IztroConfig(
            algorithm = "default",
            yearDivide = "normal",
        ),
    )

    Iztrolabe(props = props)
}
```

#### 状态管理

```kotlin
import zhiqiu.iztro.IztroInput
import zhiqiu.iztro.rememberIztro

@Composable
fun MyApp() {
    val state = rememberIztro(
        input = IztroInput(
            birthday = "2000-8-16",
            birthTime = 2,
            gender = "女",
        )
    )

    // state.chart    — 命盘数据
    // state.horoscope — 运限数据
    // state.setHoroscope(date, hour) — 切换运限日期
}
```

## 以 Git Submodule 方式引入

本仓库的每个模块（`:iztro-core`、`:shared`）都是标准的 Gradle 子工程，
因此可以不发布到 Maven，而是作为 **Git submodule** 直接挂到你的 Compose Multiplatform 工程里使用。

> 仓库地址：https://github.com/aacai/ComposeIztro

### 1. 添加 submodule

```bash
git submodule add https://github.com/aacai/ComposeIztro thirdparty/ComposeIztro
git submodule update --init --recursive
```

上面把本仓库挂到宿主工程根目录下的 `thirdparty/ComposeIztro`（路径可自定义）。

### 2. 在宿主的 `settings.gradle.kts` 中引入所需模块

```kotlin
// settings.gradle.kts
include(":iztro-core")
project(":iztro-core").projectDir = file("thirdparty/ComposeIztro/iztro-core")

include(":shared")
project(":shared").projectDir = file("thirdparty/ComposeIztro/shared")

```

`shared` 通过 project 引用依赖 `iztro-core`，两者需一并引入，否则 Gradle 解析依赖时找不到对应工程。

### 3. 版本目录（`libs.versions.toml`）对齐

各模块通过宿主工程的 `gradle/libs.versions.toml` 解析插件与依赖版本，版本不一致会报插件/依赖找不到或版本冲突。
请保证宿主版本目录包含以下关键条目（与子模块保持一致）：

| 条目 | 版本 |
|---|---|
| kotlin | 2.4.10 |
| composeMultiplatform | 1.11.1 |
| agp | 9.0.1 |
| androidx-lifecycle | 2.11.0-beta01 |
| kotlinx-datetime | 0.7.1 |
| tyme4kt | 1.5.0 |

最简单的做法：直接合并 `thirdparty/ComposeIztro/gradle/libs.versions.toml` 中的 `[versions]`/`[libraries]`/`[plugins]` 到宿主版本目录。
插件别名（`libs.plugins.*`）需能在宿主根 `build.gradle.kts` 的 `pluginManagement` 中解析（本仓库已用别名声明）。

### 4. 在宿主模块里声明依赖

```kotlin
// 任意 KMP 模块（如 :composeApp）的 build.gradle.kts
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared"))      // 紫微 UI 组件
            // implementation(project(":iztro-core")) // 仅需算法时
        }
    }
}
```

### 5. 平台接入注意事项

- **Android**：`iztro-core` 已声明 `namespace`，宿主无需重复；`minSdk ≥ 24`。
- **Web (Wasm)**：`iztro-core` 与 `shared` 仅提供 `wasmJs` target（与 `tyme4kt` 一致），宿主需 `wasmJs { browser() }`，并用 `@OptIn(ExperimentalWasmDsl::class)` 开启。
- **iOS**：各模块产出静态 framework（`baseName = "Shared"`），在宿主 iOS 工程中按常规 Compose 方式链接。
- **Desktop (JVM)**：直接 `jvm()` 即可。

### 6. 仅用算法（不引入 UI）

若只想要排盘数据、不需要 Compose 组件，只需引入 `:iztro-core`。
它是纯 Kotlin Multiplatform 库、不依赖 UI 层，用法见上文「核心引擎」。

## 许可证

MIT License
