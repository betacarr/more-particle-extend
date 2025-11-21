package name.soy.moreparticle;

import com.mojang.serialization.Codec;
import name.soy.moreparticle.calc.BestEffect;
import name.soy.moreparticle.color.ColorEffect;
import name.soy.moreparticle.command.KillParticleCommand;
import name.soy.moreparticle.custom.CustomTextureParticles;
import name.soy.moreparticle.lcolor.LifedColorEffect;
import name.soy.moreparticle.life.LifeEndRodEffect;
import name.soy.moreparticle.seq.SeqEffect;
import name.soy.moreparticle.speed.DelayedEffect;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

import java.util.function.Function;

/**
 * MoreParticle 模组主类
 * 
 * 提供多种自定义粒子效果，包括：
 * 1. color_particle - 简单颜色粒子（只设置颜色，无生命周期控制）
 * 2. best_particle - 最优计算粒子
 * 3. life_color_particle - 生命周期颜色粒子（可设置颜色、生命值、随机附加值）
 * 4. life_end_rod - 生命周期末地烛粒子
 * 5. delayed_particle - 延迟粒子
 * 6. seq_particle - 序列粒子（可设置位置、颜色、缩放序列）
 * 7. custom_particle - 自定义材质粒子（通过配置文件定义，支持自定义纹理、缩放、旋转）
 * 
 * 还提供了 /killparticle 命令用于清除指定标签的粒子。
 */
public class MoreParticle implements ModInitializer {

    /** 模组的 Identifier（用于标识模组资源） */
    public static final Identifier id = new Identifier("soy","more-particle");
    
    /**
     * 模组初始化方法
     * 
     * 在模组加载时调用，负责：
     * 1. 注册所有粒子类型到游戏注册表
     * 2. 从配置文件加载并注册自定义材质粒子
     * 3. 注册 /killparticle 命令
     */
    @Override
    public void onInitialize() {
        // 注册简单颜色粒子
        ColorEffect.register();
        // 注册最优计算粒子
        BestEffect.register();
        // 注册生命周期颜色粒子
        LifedColorEffect.register();
        // 注册生命周期末地烛粒子
        LifeEndRodEffect.register();
        // 注册延迟粒子
        DelayedEffect.register();
        // 注册序列粒子
        SeqEffect.register();
        // 从配置文件加载并注册自定义材质粒子
        CustomTextureParticles.loadAndRegister();
        // 注册命令
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            KillParticleCommand.register(dispatcher);
        });

    }

    /**
     * 注册粒子类型到游戏注册表
     * 
     * 这是一个通用的粒子类型注册方法，所有自定义粒子都通过此方法注册。
     * 
     * @param <T> 粒子效果类型，必须继承自 ParticleEffect
     * @param name 粒子的 Identifier（如 "soy:color_particle"）
     * @param factory 粒子效果工厂，用于从指令字符串或网络数据包中解析粒子参数
     * @param function 编解码器函数，用于序列化/反序列化粒子效果数据
     * @return 注册后的 ParticleType 实例
     */
    public static <T extends ParticleEffect> ParticleType<T> register(Identifier name, ParticleEffect.Factory<T> factory, final Function<ParticleType<T>, Codec<T>> function) {
        // 注册到游戏的粒子类型注册表
        // ParticleType 的第一个参数 false 表示这不是一个始终显示的粒子（如命令方块激活粒子）
        return Registry.register(Registry.PARTICLE_TYPE, name, new ParticleType<T>(false, factory) {
            /**
             * 获取粒子效果的编解码器
             * 
             * 用于将粒子效果序列化为 JSON（如数据包）或从 JSON 反序列化。
             * 
             * @return 编解码器实例
             */
            public Codec<T> getCodec() {
                return function.apply(this);
            }
        });
    }
}
