# ComposeIztro

基于 [SylarLong/iztro](https://github.com/SylarLong/iztro) 的 Kotlin Multiplatform 紫微斗数排盘与渲染引擎。

> 致谢：[aacai/ComposeIztro](https://github.com/aacai/ComposeIztro) 与 [SylarLong/iztro](https://github.com/SylarLong/iztro) 的开源工作。

## 能力

- 排盘算法：通行版 / 中州派；天盘、地盘、人盘
- 14 主星、辅星、杂曜、长生十二神、博士十二神、四化飞星
- 十二宫、五行局
- 大限、童限、流年、流月、流日、流时
- 公历 ↔ 农历互转

## 使用

```kotlin
import zhiqiu.iztro.astro.bySolar

val astrolabe = bySolar(
    solarDate = "2000-8-16",
    timeIndex = 2,       // 时辰索引 0-12
    gender = "女",
)

println(astrolabe.soul)
println(astrolabe.body)
println(astrolabe.fiveElementsClass)

astrolabe.palaces.forEach { palace ->
    println("${palace.name} (${palace.heavenlyStem}${palace.earthlyBranch})")
    palace.majorStars.forEach { star ->
        println("  ${star.name} ${star.brightness ?: ""} ${star.mutagen ?: ""}")
    }
}
```

## 许可证

MIT License
