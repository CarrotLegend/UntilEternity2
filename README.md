# UntilEternity2 1.0.0

Minecraft 1.20.1 / Forge 47.3.22 / Java 17 / Official mappings.
开发依赖：Curios 5.14.1+1.20.1，Cataclysm 3.31，Lionfish API 3.0（灾变运行依赖）。

## 功能
将 cataclysm:ring_of_grudged 从 curios:rings 移到 curios:ring。
通过 CurioAttributeModifierEvent 使用戒指原有 Curio capability，传入旧槽位标识及新槽位的 UUID，复用暴击属性修饰器。不改伤害事件，不改原物品，不改存档 NBT。
保留旧 rings 槽位定义以避免直接缩槽。为玩家声明 ring，建议基础容量 2，实际容量由整合包数据与配置共同决定。
显式 CurioAttributeModifiers NBT 覆盖保持原样；其中若绑定旧 rings，需单独评估迁移，不在本功能中重写 NBT。

## 构建
本源码包没有 Gradle Wrapper。使用 Forge 1.20.1-47.3.22 MDK 的 gradlew、gradlew.bat、gradle/wrapper/ 文件，复制到项目根目录（不覆盖本项目其他文件）；或使用本地 Gradle 8.x（建议与 MDK wrapper 一致）。
Windows：`gradlew.bat build`，产物在 build/libs。
测试：`gradlew.bat runClient`、`gradlew.bat runServer`。
客户端和服务器均安装本模组与对应依赖。首次运行需要联网解析依赖。

## 回归验证
旧存档升级前备份，并先手动取下原 rings 中的戒指；本项目不自动迁移已装备物品。测试普通 ring 能佩戴、rings 不能佩戴，其他戒指不受影响。
使用 `/attribute @s cataclysm:additional_critical_damage get`，在没有其他暴击加成时验证未佩戴 0、单枚 10、两枚 20、卸下恢复 0。
验证客户端 tooltip、存档重进、死亡复活、槽位变化、专服与其他模组的数据包优先级。
目前只核对公开源码和 API，并静态检查 JSON/TOML 结构，未编译、未构建 JAR、未运行游戏或专服。
