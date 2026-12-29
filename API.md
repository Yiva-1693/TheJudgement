# TheJudgement 玩家规则 API

适用于 Minecraft 1.20.1 Forge，Java 17。请使用含 JudgementAPI 的 1.1 构建，旧 1.1 不含此类。网络协议为 2，客户端和服务端需要一起更新。

## 接入

开发时把新版 thejudgement-1.1.jar 放入调用方项目的 libs 目录，在 ForgeGradle 的 build.gradle 中加入以下声明，运行时单独安装本模组。

```groovy
repositories { flatDir { dirs 'libs' } }
dependencies { implementation fg.deobf('local:thejudgement:1.1') }
```

在逻辑服务端主线程使用在线 ServerPlayer 调用。规则按 UUID 保存，跨死亡和维度保留，退出服务器、停服或显式重置时清除。需要持久规则时由调用方在登录时重新应用。多个模组设置同一字段时，最后一次设置生效。resetRules 清除该玩家的全部覆盖。

```java
import com.yiva.thejudgement.api.JudgementAPI;
import com.yiva.thejudgement.entity.BeamEntity.Mode;
import net.minecraft.server.level.ServerPlayer;

public class MatchRules {
    public static void start(ServerPlayer p) {
        JudgementAPI.setEnergyRegen(p, 0);
        JudgementAPI.setEnergyCost(p, 50);
        JudgementAPI.setHitRefund(p, false);
        JudgementAPI.setModeEnabled(p, Mode.SWEEP, false);
        JudgementAPI.setDamagePerTick(p, 10);
        JudgementAPI.setFriendlyFire(p, false);
    }

    public static void end(ServerPlayer p) {
        JudgementAPI.resetRules(p);
    }
}
```

模式为 DIRECT_BOMB（普通左键）、BOMB（潜行左键）、SWEEP（右键）。setModeEnabled(p, mode, true) 单独解禁。禁用会立即移除该玩家此模式的在场光束，已扣能量不退。用 isModeEnabled(p, mode) 查询。

## 属性

所有设置的第一个参数都是 ServerPlayer。未设置的属性使用原有规则。数值覆盖强化后的最终值。伤害、半径、蓄力和发射时长在生成光束时确定。

| 方法 | 第二个参数 |
| --- | --- |
| setEnergyRegen | 每秒回能，整数 0 到 1000000 |
| setEnergyCost | 每次消耗，整数 0 到 1000000 |
| setMaxEnergy | 临时共享池上限，整数 1 到 1000000 |
| setDamagePerTick | 每 tick 伤害，整数 0 到 1000000 |
| setBeamRadius | 光柱半径，0.05 到 64 格 |
| setTargetRange | 轰炸射线选取距离，1 到 512 格 |
| setChargeTime | 前摇，0 到 600 秒，按 tick 计算 |
| setFiringTime | 发射持续时间，0.05 到 600 秒 |
| setHitRefund | false 禁止直接轰炸返还本次消耗 |
| setRapidFire | false 禁止已有光束时再次施法 |
| setFriendlyFire | false 跳过原版 isAlliedTo 判定的友方 |
| setSlowdown | false 关闭客户端蓄力减速 |

查询数值使用同名 get 方法。getEnergyRegen、getDamagePerTick、getMaxEnergy 和 getEnergy 需要额外传入法杖 ItemStack。布尔值使用 isHitRefundEnabled 等方法。无效数值会抛出 IllegalArgumentException。

## 能量归属

默认每把法杖独立储能。首次调用 setMaxEnergy 会创建满能量的个人临时池，多把法杖共享，原有物品能量暂停使用。再次设置上限只截断超额部分。恢复速度默认取物品栏第一把法杖的强化值。重置时丢弃临时池，恢复使用物品自身能量。提示文字显示可用能量，原版耐久条仍表示物品本身的耐久。

对法杖使用 JudgementAPI.restoreEnergy(p, stack, amount) 增加能量，或 consumeEnergy(p, stack, amount) 扣除并检查布尔返回值。旧 JudgementStaffItem 方法只操作物品本身。首次启用共享池和调用 resetRules 时都会清除该玩家的在场光束，避免返还能量跨池结算。

## 测试

使用 Gradle 8.8 运行 `gradle runGameTestServer -PapiGameTest -x downloadAssets`。发布构建使用 `gradle build`，不传测试属性。
