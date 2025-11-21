package name.soy.moreparticle.client;

import name.soy.moreparticle.calc.BestParticle;
import name.soy.moreparticle.color.ColoredParticle;
import name.soy.moreparticle.custom.CustomTextureParticle;
import name.soy.moreparticle.lcolor.LifedColoredParticle;
import name.soy.moreparticle.life.LifeEndRodParticle;
import name.soy.moreparticle.life.LifeFireWorkParticle;
import name.soy.moreparticle.seq.SeqParticle;
import name.soy.moreparticle.speed.DelayedParticle;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;

import java.util.HashMap;
import java.util.HashSet;

/**
 * MoreParticle 客户端初始化类
 * 
 * 负责在客户端注册所有粒子工厂，并管理粒子的标签系统。
 * 
 * 粒子标签系统用于通过 /killparticle 命令批量清除指定标签的粒子。
 * 例如，可以通过标签将一组粒子标记为 "explosion"，然后使用 /killparticle explosion 清除它们。
 */
@Environment(EnvType.CLIENT)
public class MoreParticleClient implements ClientModInitializer {
	/**
	 * 粒子标签映射表
	 * 
	 * Key: 标签名称（如 "explosion"、"projectile" 等）
	 * Value: 该标签下的所有粒子实例集合
	 * 
	 * 用于通过标签快速查找所有相关的粒子。
	 */
	public static final HashMap<String, HashSet<Particle>> particleTags = new HashMap<>();
	
	/**
	 * 粒子到标签的映射表
	 * 
	 * Key: 粒子实例
	 * Value: 该粒子的标签名称
	 * 
	 * 用于通过粒子实例快速查找其标签，或在粒子被清除时从标签集合中移除。
	 */
	public static final HashMap<Particle, String> tagParticles = new HashMap<>();

	/**
	 * 客户端初始化方法
	 * 
	 * 在客户端加载时调用，负责：
	 * 1. 注册所有粒子工厂到客户端粒子系统
	 * 2. 初始化粒子标签系统
	 * 
	 * 每个粒子工厂负责创建该粒子类型的渲染实例。
	 */
	@Override
	public void onInitializeClient() {
		// 注册简单颜色粒子工厂
		ColoredParticle.register();
		// 注册生命周期末地烛粒子工厂
		LifeEndRodParticle.register();
		// 注册生命周期烟花粒子工厂
		LifeFireWorkParticle.register();
		// 注册最优计算粒子工厂
		BestParticle.register();
		// 注册生命周期颜色粒子工厂
		LifedColoredParticle.register();
		// 注册延迟粒子工厂
		DelayedParticle.register();
		// 注册序列粒子工厂
		SeqParticle.register();
		// 注册自定义材质粒子工厂（从配置文件读取定义）
		CustomTextureParticle.registerFactories();
		// 网络接收器（预留，用于未来的网络功能）
//		ClientPlayNetworking.registerGlobalReceiver(MoreParticle.id, (client, handler, buf, responseSender) -> {
//
//		});
	}
}
