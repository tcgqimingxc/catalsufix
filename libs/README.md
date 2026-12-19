# 本地编译依赖（可选）

构建默认通过 Modrinth Maven 解析原模组 `create-aeronautics-transmission-linkage:0.2.9` 作为编译期依赖，本仓库不再分发原模组的代码或二进制。

如需离线构建，可把官方原模组 0.2.9 的 jar 放到本目录，文件名保持为 `create_aeronautics_transmission_linkage-0.2.9.jar`（或 `aeronautics_utility_objects-0.2.9.jar`）。`build.gradle` 会优先使用本目录的本地 jar。

该原模组由 enxv233 以 CC BY-NC 4.0 许可发布，不属于本仓库的 MIT 许可范围。
