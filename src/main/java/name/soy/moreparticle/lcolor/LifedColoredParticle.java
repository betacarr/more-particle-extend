package name.soy.moreparticle.lcolor;

import name.soy.moreparticle.MoreParticle;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.AnimatedParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.Identifier;

import java.util.Random;

/**
 * 生命周期颜色粒子客户端渲染类
 * 
 * 继承自 AnimatedParticle，支持自定义颜色和生命周期控制的粒子效果。
 * 
 * 特点：
 * 1. 支持自定义颜色（通过 /particle 指令传入）
 * 2. 支持自定义生命周期（基础生命值 + 随机附加值）
 * 3. 缩放比例为原大小的 150%（比 ColoredParticle 更大）
 * 4. 使用默认的纹理动画（从资源包配置读取）
 * 
 * 粒子会逐渐缩小并淡出，直到生命周期结束。
 * 生命周期为 life + [0, rand-1] 游戏刻，例如 life=40, rand=10，则存活时间为 40 到 49 游戏刻。
 * 
 * 这是 ColoredParticle 的增强版本，增加了生命周期控制功能。
 * 自定义材质粒子（CustomTextureParticle）的行为与此粒子类似。
 */
public class LifedColoredParticle extends AnimatedParticle {

	/**
	 * 注册生命周期颜色粒子工厂到客户端粒子系统
	 * 
	 * 此方法应在客户端初始化时调用（MoreParticleClient.onInitializeClient）。
	 * 工厂负责创建 LifedColoredParticle 实例。
	 */
	public static void register() {
		ParticleFactoryRegistry.getInstance().register(LifedColorEffect.type, Factory::new);
	}

	/**
	 * 构造函数
	 * 
	 * @param world 客户端世界实例
	 * @param x 粒子初始X坐标
	 * @param y 粒子初始Y坐标
	 * @param z 粒子初始Z坐标
	 * @param velocityX 粒子初始X方向速度
	 * @param velocityY 粒子初始Y方向速度
	 * @param velocityZ 粒子初始Z方向速度
	 * @param spriteProvider 精灵提供器（用于获取纹理）
	 * @param color 粒子颜色（ARGB 格式的整数）
	 * @param time 基础存活时间（游戏刻数）
	 * @param random 随机附加存活时间（游戏刻数），实际存活时间为 time + [0, random-1]
	 */
	protected LifedColoredParticle(
			ClientWorld world,
			double x, double y, double z,
			double velocityX, double velocityY, double velocityZ,
			SpriteProvider spriteProvider, int color,
			int time, int random
	) {
		// 调用父类构造函数，使用默认的缩放速度（-5.0E-4F，即每秒缩小约 0.001）
		super(world, x, y, z, spriteProvider, -5.0E-4F);
		// 设置粒子速度
		this.velocityX = velocityX;
		this.velocityY = velocityY;
		this.velocityZ = velocityZ;
		// 设置粒子缩放比例为原大小的 150%（比 ColoredParticle 的 75% 更大）
		this.scale *= 1.5F;
		// 设置粒子最大存活时间：基础生命值 + 随机附加值
		// 例如 time=40, random=10，则存活时间为 40 + [0,9] = 40 到 49 游戏刻
		this.setMaxAge(time + new Random().nextInt(random));
		// 设置粒子颜色（从 ARGB 整数转换为 RGB 浮点数）
		this.setColor(color);
		// 设置初始纹理帧（根据粒子年龄）
		this.setSpriteForAge(spriteProvider);
	}

	/**
	 * 生命周期颜色粒子工厂类
	 * 
	 * 负责创建 LifedColoredParticle 实例。
	 * 每个粒子类型对应一个工厂，工厂保存了该粒子的精灵提供器。
	 */
	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleFactory<LifedColorEffect> {
		/** 精灵提供器（用于获取粒子纹理） */
		private final SpriteProvider spriteProvider;

		/**
		 * 构造函数
		 * 
		 * @param spriteProvider 精灵提供器（由粒子系统提供）
		 */
		public Factory(SpriteProvider spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		/**
		 * 创建粒子实例
		 * 
		 * @param effect 粒子效果参数（包含颜色、生命值等，来自 /particle 指令）
		 * @param clientWorld 客户端世界
		 * @param x 粒子初始X坐标
		 * @param y 粒子初始Y坐标
		 * @param z 粒子初始Z坐标
		 * @param dx 粒子初始X方向速度
		 * @param dy 粒子初始Y方向速度
		 * @param dz 粒子初始Z方向速度
		 * @return 创建的粒子实例
		 */
		public Particle createParticle(LifedColorEffect effect, ClientWorld clientWorld, double x, double y, double z, double dx, double dy, double dz) {
			// 创建粒子实例，传入颜色、基础生命值和随机附加值
			return new LifedColoredParticle(clientWorld, x, y, z, dx, dy, dz, this.spriteProvider, effect.color, effect.life, effect.rand);
		}
	}
}
