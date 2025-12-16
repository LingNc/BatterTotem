# BatterTotem

[English](README.md) | 简体中文

这是一个 Paper 服务端插件，允许“不死图腾”在玩家背包的任意位置触发，而不仅仅限于手持。

## 构建 (Building)

```
mvn clean package
```

生成的 jar 文件将位于 `target/BatterTotem-x.x.jar`。

## 命令与权限 (Commands & Permissions)

  - `/battertotem reload` — 重载配置文件 (权限: `battertotem.admin`)。
  - `battertotem.use` — 允许触发背包内的图腾 (默认: true)。
  - `battertotem.admin` — 允许执行管理操作 (默认: op)。

## 配置 (Configuration)

默认设置请查看 `src/main/resources/config.yml`。您可以自行调整背包检测范围和触发效果，以适应您服务器的平衡性。