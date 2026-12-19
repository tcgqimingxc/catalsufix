# 动能转化轴承：无应力上限补丁

这是一个面向 **Create Aeronautics: Transmission & Linkage**（`aeronautics_utility_objects`）0.2.9 的 NeoForge 1.21.1 补丁模组。它只修改原模组的动能转化轴承（`damping_stress_bearing`，英文名 Kinetic Conversion Bearing），解除其应力输出上限。

仓库地址：<https://github.com/tcgqimingxc/catalsufix>

## 效果

- **移除 200,000 SU 的硬上限。** 达到额定转速后，输出应力继续随实际输入转速和阻力线性增长。
- **移除黑名单抑制的 40,000 SU 上限。** 即使检测到原本会触发抑制的方块，轴承也不再降低应力输出，也不再显示“限制为 40,000 SU”的提示。
- **保留原有转速、阻力与安全逻辑。** 输出转速仍按原模组额定值封顶（默认 256 RPM）；零转速、零阻力、非有限输入转速仍然输出 0；配置项 `max_full_speed_stress_output` 仍作为额定工况下的参考输出。
- **更新物品提示。** 原版提示中的“应力输出最高 200000 SU”会替换为无上限说明（`zh_cn` / `en_us`）。

以默认配置、满阻力 256 为例（额定 256 RPM、参考输出 200,000 SU）：

| 实际输入转速 | 旧版输出应力 | 补丁后输出应力 |
| ---: | ---: | ---: |
| 64 RPM | 25,000 SU | 25,000 SU |
| 256 RPM | 200,000 SU（封顶） | 200,000 SU |
| 512 RPM | 200,000 SU（封顶） | 400,000 SU |
| 1024 RPM | 200,000 SU（封顶） | 800,000 SU |

在默认阻力 64 时，256 RPM 输出 50,000 SU；输入超过额定转速后同样不再封顶（例如 1024 RPM 时为 200,000 SU，继续提高转速即可超过旧上限）。

> 这是“解除上限”，不是让零转速/零阻力也凭空输出固定无限大应力；输出仍由轴承的真实输入驱动。

## 源码依据与实现

阅读提供源码后确认，真正的限制在：

- `aeronautics-utility-objects-main/src/main/java/com/enxv/aerouniversaljoint/content/DampingStressOutputModel.java`
  - `calculateCapacity(...)`：旧版执行 `Math.min(maxFullSpeedStressOutput, requestedCapacity)`，并在 `suppressed` 时再套用 `Math.min(dampingSuppressedStressOutput(), cappedCapacity)`；上下限分别来自 `AeroUniversalJointConfig` 的默认 200,000 与 40,000 SU。
  - `calculateFullSpeedCapacity(...)` 只是额定工况的参考容量，不构成运行时封顶，因此未改。
- `.../content/DampingStressBearingBlockEntity.java`
  - `refreshStressOutputSuppressionState()` 负责扫描黑名单并把 `stressOutputSuppressed` 置为 `true`，进而触发 40,000 SU 限制与警告提示。补丁覆写为空操作，使该状态不再被置位。
- `.../content/DampingStressBearingBlockItem.java`
  - `appendHoverText(...)` 添加了旧的“最高 200000 SU”提示行。补丁在末尾注入，移除旧提示并追加新的无上限说明。

补丁用 Mixin 的 `@Overwrite` 覆写前两处（`DampingStressOutputModel` 是 `final` 类、方法为静态，普通 Java 继承无法覆盖，但 Mixin 可以），用 `@Inject(at = @At("TAIL"))` 处理提示行。计算逻辑抽到 `UncappedStressOutput`，便于独立验证。

保留的限制：

- `DampingOutputKinetics.publishOutput(...)` 中的输出转速封顶（默认 256 RPM）属于转速限制，不是应力限制，未改动。
- `UncappedStressOutput` 只在浮点结果溢出时饱和到 `Float.MAX_VALUE`，避免把 `Infinity`/`NaN` 传播进 Create 的应力网络；这是数值安全边界，不是设计上的应力上限。

## 环境与依赖

- Minecraft 1.21.1，Java 21
- NeoForge 21.1.226 以上（构建使用 21.1.228；运行时验证使用 21.1.267）
- 原模组 `aeronautics_utility_objects` 0.2.9（补丁依赖 `[0.2.9,)`）
- 原模组本身要求：Create 6.0.10+、Sable 2.x、Simulated 1.3.0+

## 构建

在仓库根目录执行：

```powershell
.\gradlew.bat build
```

产物在 `build/libs/aeronautics_utility_sufix-1.0.0.jar`，仓库根目录也提供了一份可直接下载的 `aeronautics_utility_sufix-1.0.0.jar`。

首次构建需要联网下载 Minecraft/NeoForge 依赖，以及作为编译期依赖的原模组 0.2.9（通过 Modrinth Maven 获取，不由本仓库分发）。如需离线构建，可把官方原模组 jar 放入 `libs/`（`*.jar` 已被 `.gitignore` 忽略），构建脚本会优先使用它。

**不要把 `libs/` 里的原模组 jar 放进 `mods` 文件夹**——安装时只需使用你已有的原模组和本补丁 jar，否则会出现两个相同的 `aeronautics_utility_objects`。

## 安装

1. 保留你现有的原模组 `create_aeronautics_transmission_linkage-0.2.9.jar` 以及 Create、Sable、Simulated 等依赖。
2. 将 `aeronautics_utility_sufix-1.0.0.jar` 放入同一 `mods` 文件夹。
3. 启动游戏。日志中应出现：
   `Loaded uncapped stress output patch for the kinetic conversion bearing.`

## 验证记录

- `.\gradlew.bat build` 通过，包含 `verifyUncappedStress`；18 项公式检查全部通过。
- 使用 NeoForge 21.1.267 专用服务器，加载原模组 0.2.9、Create 6.0.10、Sable 2.0.6、Create Aeronautics（Simulated 1.3.3）与补丁 jar，服务器正常到达 `Done`，无补丁 Mixin 应用错误。
- 额外的临时运行时探针（不随模组发布）在服务器启动后直接调用补丁后的原模组方法，结果：
  - 正常 1024 RPM / 满阻力：`800000.0`（旧版会截为 `200000.0`）
  - 黑名单抑制状态下 1024 RPM：`800000.0`（旧版会截为 `40000.0`）
  - 黑名单抑制状态下 64 RPM / 满阻力：`50000.0`（旧版会截为 `40000.0`）
  - 256 RPM / 默认阻力 64：`50000.0`（未改动的额定区间保持原值）
  - `NaN` 输入：`0.0`
  - 物品 `appendHoverText` 输出中旧的 `tooltip.aeronautics_utility_objects.damping_bearing_stress` 已消失，新的 `tooltip.aeronautics_utility_sufix.damping_bearing_stress` 出现。
  - 将轴承的 `stressOutputSuppressed` 设为 `true` 后调用被覆写的 `refreshStressOutputSuppressionState`，字段保持 `true`（旧逻辑会将其复位为 `false`），确认黑名单抑制扫描已被空操作覆盖。

## 兼容范围

补丁针对所提供的 0.2.9 源码编写，并使用原模组的内部类名与方法签名。若原模组后续版本改动 `DampingStressOutputModel`、`refreshStressOutputSuppressionState` 或 `DampingStressBearingBlockItem.appendHoverText`，需要重新核对；同类的其它应力修改模组可能与本补丁冲突。

## 许可证

本补丁自身的源代码、资源与构建脚本采用 MIT 许可证，见 [LICENSE](LICENSE)。Copyright (c) 2026 tcgqimingxc。

原模组 **Create Aeronautics: Transmission & Linkage** 的版权归 enxv233 所有，以 [CC BY-NC 4.0](https://creativecommons.org/licenses/by-nc/4.0/) 发布。本仓库不包含、也不再分发原模组的源代码或二进制；构建时从 Modrinth Maven 下载的官方 0.2.9 仅作为编译期依赖，不属于本仓库 MIT 许可的授权范围。
