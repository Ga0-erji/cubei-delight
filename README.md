# Cubei Delight · 粗贝乐事

Cubei Delight 是一款面向 Minecraft 1.21.11 的 Fabric 烹饪与探索模组。它围绕粗贝、花生和辣椒，添加食材、作物、捕贝笼与多种贝类料理，让采集、加工和烹饪相互衔接。

## 主要内容

- **粗贝与料理**：获取粗贝，用刀切开取得贝壳和贝肉；制作忧郁粗贝汤、酱香粗贝和红温粗贝等食物。花生与辣椒可以种植，花生还能制成花生酱。
- **探索与收集**：捕贝笼与超级捕贝笼、村庄里的花生作物、钓鱼战利品，以及可用碎片合成的照片。
- **装备**：红温粗贝剑、红温粗贝镐和酱香粗贝剑。装备效果、食物效果和掉落规则以源码与资源文件为准。

项目仍在开发中，玩法、配方和数值可能调整，尚不保证存档兼容性。

## 开发环境

| 组件 | 项目配置 |
| --- | --- |
| Minecraft | 1.21.11 |
| Java | 21 |
| Fabric Loader | 0.20.1（模组声明的最低版本为 0.20.1） |
| Fabric API | 0.141.7+1.21.11 |
| Yarn 映射 | 1.21.11+build.6 |
| Fabric Loom | 1.17.11 |
| Gradle Wrapper | 9.7.1 |

在开发环境之外运行模组时，除 Fabric API 外，还需要安装 Farmer's Delight（Refabricated）和 Delight Lib。依赖坐标及仓库配置见 [build.gradle](build.gradle)。

## 构建

需要 JDK 21。首次构建需要联网下载 Gradle 和依赖；项目使用 Fabric Loom 与 Gradle 配置缓存，不需要单独安装 Gradle。

Windows：

```powershell
.\gradlew.bat build
```

macOS / Linux：

```bash
./gradlew build
```

构建产物位于 `build/libs/`。Gradle Wrapper 的下载地址配置在 [gradle-wrapper.properties](gradle/wrapper/gradle-wrapper.properties)，首次构建时可能需要顺畅访问该镜像。

## 项目结构

- `src/main/java/`：通用逻辑、物品与方块注册、效果、方块实体与 mixin。
- `src/client/java/`：客户端入口与数据生成入口。
- `src/main/resources/assets/cubei_delight/`：中英文文本、模型与贴图。
- `src/main/resources/data/cubei_delight/`：配方、进度、战利品表、标签和世界生成数据。

## 参与贡献

欢迎通过本仓库的 Issues 报告问题或提出建议。提交前请先检查 `git diff`，不要提交 `run/`、`build/`、IDE 配置、个人存档或登录凭据；这些本地路径已尽量列入 `.gitignore`。仓库目前未包含自动化测试。

## 许可证

项目沿用 [CC0 1.0 Universal](LICENSE) 许可证。Farmer's Delight、Delight Lib、Fabric 及其他第三方依赖不包含在本仓库的源代码中，并各自遵循其原有许可证。
