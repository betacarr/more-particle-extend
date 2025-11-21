## 自定义材质粒子指南

以下步骤适用于本模组新增的“自定义材质粒子”系统。该系统沿用了原版资源包的数据驱动粒子纹理/动画方式，同时提供了配置化尺度（scale）控制，默认与 `lifecolor` 粒子的生命周期与颜色参数保持一致。

### 1. 准备配置文件

1. 游戏启动后会在 `config/moreparticle/` 下自动生成 `custom_particles.json`。若未生成，可手动创建该文件。
2. 文件结构如下，可配置多个粒子条目：

```
{
  "particles": [
    {
      "id": "soy:custom_particle",
      "scale": 0.6,
      "rotation": 0.0
    },
    {
      "id": "demo:sakura",
      "scale": 0.9,
      "rotation": 180.0
    }
  ]
}
```

- `id`：要注册的粒子命名空间与路径（`<namespace>:<path>`）。系统会为每个条目注册一个粒子类型，可通过 `/particle <id>` 使用。
- `scale`：粒子缩放，等同于 `AnimatedParticle` 的基础尺寸（建议 0.2～2.0）。
- `rotation`：每秒旋转的角速度，单位为 **度/秒**，`0` 表示不旋转；正值顺时针、负值逆时针。

> 修改该文件后需重启游戏/服务器以重新注册粒子类型。

### 2. 准备粒子纹理与动画

纹理沿用原版资源包机制，可放在任意资源包内：

1. 在资源包中创建 PNG：`assets/<namespace>/textures/particle/<texture_name>.png`。
2. 如需动画，在同路径下放置 `<texture_name>.png.mcmeta`，格式与原版相同（`animation.frametime`、`frames` 等）。
3. 在 `assets/<namespace>/particles/<path>.json` 定义粒子到纹理的映射（`<path>` 要与 `config` 里的粒子 id path 保持一致）。`textures` 数组里的每一项都是“资源 id”，**不要手动把 `textures/particle/` 目录写进去**。例如你的粒子 id 为 `soy:custom_particle`，贴图放在 `assets/soy/textures/particle/custom_particle.png`，则 JSON 写：

```
{
  "textures": [
    "soy:custom_particle"
  ]
}
```

若动画需要多张贴图，可按原版语法在 `textures` 数组中写多条记录。所有贴图依旧只会读取透明度通道，颜色由粒子指令传入的 `color` 参数负责。粒子的旋转效果由 `rotation` 字段驱动，每秒旋转 `|rotation|` 度（顺时针为正值）；若想要慢速旋转，可配置小数值，例如 `15.0` 表示约 24 秒转一圈。

> **命名规则提醒**：粒子 JSON 中的纹理 id 会被客户端自动拼接到 `textures/particle/` 目录，因此 `soy:custom_particle` 实际指向 `assets/soy/textures/particle/custom_particle.png`。请勿写成 `soy:particle/custom_particle`，否则路径会被拼成 `textures/particle/particle/...`，导致纹理缺失。模组自带的兜底粒子现在使用了与 `lifecolor` 相同的 `minecraft:glitter_*` 序列，只有在找不到资源包纹理时才会退回该材质。

### 3. 生成粒子

- 指令：`/particle soy:custom_particle <x> <y> <z> <dx> <dy> <dz> <speed> <count> normal`
- 传参与 `lifecolor` 一致：`color`（整数 ARGB）、`life`（存活 tick）、`rand`（随机附加寿命）。
- 例：`/particle soy:custom_particle ~ ~2 ~ 0 0 0 16711833 40 10` 会在头顶生成粉色、寿命 40±10 tick 的自定义粒子。

> **命名规则提醒**：粒子 JSON 填写的纹理 id 会被拼接到 `textures/particle/` 目录，因此 `soy:custom_particle` 实际指向 `assets/soy/textures/particle/custom_particle.png`。不要再手动写 `particle/` 前缀，否则路径会被重复一次，导致日志中出现 `textures/particle/particle/...` 的缺贴图错误。

### 4. 常见问题

- **纹理不生效**：确认资源包已启用；`particles/<path>.json` 中的命名空间/路径要与 `config` 的粒子 id 一致；`textures` 数组填写的是资源 id（不含 `textures/particle/`）。
- **缩放/旋转无效**：检查 `scale`、`rotation` 是否为数字；修改 config 后需重启或至少重新进入世界，以便新注册的粒子重新加载。
- **资源包加载失败**：`pack.mcmeta` 必须是合法 JSON，并且 `pack_format` 对应当前版本（1.19.2 为 `9`）。若文件为空或缺字段，日志会提示 “Couldn't load pack metadata / Missing pack_format”。
- **想在 config 中放纹理？** 当前推荐放在资源包内；如需将 PNG 放进 `config`，可制作一个只包含贴图的资源包并放入 `resourcepacks` 文件夹加载。

完成以上步骤后，即可通过 JSON/资源包的组合方式批量扩展新的自定义材质粒子，而无需编写额外 Java 代码。祝你玩得开心！

### 5. GUI 辅助工具

如果你不想手动编辑 JSON，可以运行 `python tools/particleregister.py` 打开内置的 ParticleRegister GUI。它能帮你：

- 选择命名空间、粒子路径、scale 与 rotation，自动写入 `config/moreparticle/custom_particles.json`。
- 为指定命名空间生成 `assets/<namespace>/particles/<path>.json` 文件，并确保 `textures` 字段格式正确。
- 以列表形式预览当前 `custom_particles.json` 中已注册的粒子，避免重复。

在生成前记得先关闭游戏或确保它不会覆盖配置文件；生成后于游戏内重载资源即可看到新粒子。

