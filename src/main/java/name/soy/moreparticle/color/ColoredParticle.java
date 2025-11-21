package name.soy.moreparticle.color;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.AnimatedParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;

/**
 * 简单颜色粒子客户端渲染类
 * 
 * 继承自 AnimatedParticle，支持自定义颜色的粒子效果。
 * 
 * 特点：
 * 1. 支持自定义颜色（通过 /particle 指令传入）
 * 2. 使用默认的生命周期和动画行为
 * 3. 缩放比例为原大小的 75%
 * 4. 使用默认的纹理动画（从资源包配置读取）
 * 
 * 粒子会逐渐缩小并淡出，直到生命周期结束。
 * 如果需要控制生命周期，请使用 LifedColoredParticle。
 */
public class ColoredParticle extends AnimatedParticle {

	/**
	 * 注册颜色粒子工厂到客户端粒子系统
	 * 
	 * 此方法应在客户端初始化时调用（MoreParticleClient.onInitializeClient）。
	 * 工厂负责创建 ColoredParticle 实例。
	 */
	public static void register() {
		ParticleFactoryRegistry.getInstance().register(ColorEffect.type, ColoredParticle.Factory::new);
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
	 */
	protected ColoredParticle(
			ClientWorld world,
			double x, double y, double z,
			double velocityX, double velocityY, double velocityZ,
			SpriteProvider spriteProvider, int color
	) {
		// 调用父类构造函数，使用默认的缩放速度（-5.0E-4F，即每秒缩小约 0.001）
		super(world, x, y, z, spriteProvider, -5.0E-4F);
		// 设置粒子速度
		this.velocityX = velocityX;
		this.velocityY = velocityY;
		this.velocityZ = velocityZ;
		// 设置粒子缩放比例为原大小的 75%
		this.scale *= 0.75F;
		// 设置粒子颜色（从 ARGB 整数转换为 RGB 浮点数）
		this.setColor(color);
		// 设置初始纹理帧（根据粒子年龄）
		this.setSpriteForAge(spriteProvider);
	}

	/**
	 * 颜色粒子工厂类
	 * 
	 * 负责创建 ColoredParticle 实例。
	 * 每个粒子类型对应一个工厂，工厂保存了该粒子的精灵提供器。
	 */
	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleFactory<ColorEffect> {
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
		 * @param effect 粒子效果参数（包含颜色，来自 /particle 指令）
		 * @param clientWorld 客户端世界
		 * @param x 粒子初始X坐标
		 * @param y 粒子初始Y坐标
		 * @param z 粒子初始Z坐标
		 * @param dx 粒子初始X方向速度
		 * @param dy 粒子初始Y方向速度
		 * @param dz 粒子初始Z方向速度
		 * @return 创建的粒子实例
		 */
		public Particle createParticle(ColorEffect effect, ClientWorld clientWorld, double x, double y, double z, double dx, double dy, double dz) {
			// 创建粒子实例，传入颜色值
			return new ColoredParticle(clientWorld, x, y, z, dx, dy, dz, this.spriteProvider, effect.color);
		}
	}
}
