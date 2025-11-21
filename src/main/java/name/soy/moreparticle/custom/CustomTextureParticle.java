package name.soy.moreparticle.custom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.AnimatedParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;

/**
 * 自定义材质粒子客户端渲染类
 * 
 * 继承自 AnimatedParticle，支持：
 * 1. 自定义纹理（通过资源包配置）
 * 2. 自定义缩放（通过配置文件配置）
 * 3. 自定义旋转速度（通过配置文件配置）
 * 4. 自定义颜色（通过 /particle 指令传入）
 * 5. 自定义生命周期（通过 /particle 指令传入）
 * 
 * 粒子行为与 lifecolor 粒子类似，但增加了旋转功能。
 * 旋转速度由配置文件的 rotation 字段指定（单位：度/秒）。
 * 当 rotation 为 0 时不旋转，正值顺时针，负值逆时针。
 */
@Environment(EnvType.CLIENT)
public class CustomTextureParticle extends AnimatedParticle {

	/** 
	 * 旋转速度（弧度/游戏刻）
	 * 
	 * 负值表示顺时针旋转（Minecraft 使用左手坐标系，Y轴向上）。
	 * 这个值在构造时从配置的度/秒转换为弧度/游戏刻。
	 */
	private final float rotationSpeed;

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
	 * @param effect 粒子效果参数（包含颜色、生命值等）
	 * @param configuredScale 配置的缩放比例（来自配置文件）
	 * @param rotationSpeedDegreesPerSecond 旋转速度（度/秒，来自配置文件）
	 */
	private CustomTextureParticle(
		ClientWorld world,
		double x, double y, double z,
		double velocityX, double velocityY, double velocityZ,
		SpriteProvider spriteProvider,
		CustomTextureParticleEffect effect,
		float configuredScale,
		float rotationSpeedDegreesPerSecond
	) {
		// 调用父类构造函数，使用与 lifecolor 相同的缩放速度（-5.0E-4F）
		super(world, x, y, z, spriteProvider, -5.0E-4F);
		// 设置粒子速度
		this.velocityX = velocityX;
		this.velocityY = velocityY;
		this.velocityZ = velocityZ;
		// 设置粒子最大存活时间：基础生命值 + 随机附加值
		// 例如 life=40, rand=10，则存活时间为 40 + [0,9] 游戏刻
		this.maxAge = effect.getLife() + this.random.nextInt(effect.getRand());
		// 设置粒子缩放比例（来自配置文件）
		this.scale = configuredScale;
		// 将旋转速度从度/秒转换为弧度/游戏刻
		// Minecraft 每秒 20 游戏刻，所以除以 20
		// 使用负值以实现顺时针旋转（左手坐标系）
		this.rotationSpeed = (float) Math.toRadians(rotationSpeedDegreesPerSecond) / 20f;
		// 解析颜色值（ARGB 格式的整数）
		int color = effect.getColor();
		// 提取红色分量（右移16位并取低8位）
		float r = ((color >> 16) & 0xFF) / 255F;
		// 提取绿色分量（右移8位并取低8位）
		float g = ((color >> 8) & 0xFF) / 255F;
		// 提取蓝色分量（直接取低8位）
		float b = (color & 0xFF) / 255F;
		// 设置粒子颜色
		this.setColor(r, g, b);
		// 设置初始纹理帧（根据粒子年龄）
		this.setSpriteForAge(spriteProvider);
	}

	/**
	 * 每游戏刻更新粒子状态
	 * 
	 * 此方法会在每个游戏刻（1/20秒）被调用一次。
	 * 主要功能：
	 * 1. 更新粒子旋转角度（如果 rotationSpeed != 0）
	 * 2. 调用父类的 tick() 方法处理移动、动画等
	 */
	@Override
	public void tick() {
		// 保存上一帧的角度（用于平滑插值）
		this.prevAngle = this.angle;
		// 更新当前角度（加上旋转速度）
		// 由于 rotationSpeed 已经为负值（顺时针），这里直接加上即可
		this.angle += -this.rotationSpeed;
		// 调用父类方法处理其他逻辑（移动、纹理动画等）
		super.tick();
	}

	/**
	 * 注册所有自定义粒子的工厂
	 * 
	 * 此方法应在客户端初始化时调用（MoreParticleClient.onInitializeClient）。
	 * 会为配置文件中定义的每个粒子注册一个工厂，
	 * 工厂会使用配置的 scale 和 rotation 值创建粒子实例。
	 */
	public static void registerFactories() {
		ParticleFactoryRegistry registry = ParticleFactoryRegistry.getInstance();
		// 遍历所有已注册的粒子定义
		for (CustomTextureParticles.TypedDefinition entry : CustomTextureParticles.getTypedDefinitions()) {
			// 为每个粒子类型注册工厂
			// 工厂闭包会捕获配置的 scale 和 rotation 值
			registry.register(entry.type(), spriteProvider -> new Factory(spriteProvider, entry.definition().scale(), entry.definition().rotation()));
		}
	}

	/**
	 * 粒子工厂类
	 * 
	 * 负责创建 CustomTextureParticle 实例。
	 * 每个粒子类型对应一个工厂，工厂保存了该粒子的配置信息（scale、rotation）。
	 */
	private static class Factory implements ParticleFactory<CustomTextureParticleEffect> {
		/** 精灵提供器（用于获取粒子纹理） */
		private final SpriteProvider spriteProvider;
		/** 粒子缩放比例（来自配置文件） */
		private final float scale;
		/** 粒子旋转速度（度/秒，来自配置文件） */
		private final float rotation;

		/**
		 * 构造函数
		 * 
		 * @param spriteProvider 精灵提供器
		 * @param scale 粒子缩放比例
		 * @param rotation 粒子旋转速度（度/秒）
		 */
		private Factory(SpriteProvider spriteProvider, float scale, float rotation) {
			this.spriteProvider = spriteProvider;
			this.scale = scale;
			this.rotation = rotation;
		}

		/**
		 * 创建粒子实例
		 * 
		 * @param effect 粒子效果参数（包含颜色、生命值等，来自 /particle 指令）
		 * @param world 客户端世界
		 * @param x 粒子初始X坐标
		 * @param y 粒子初始Y坐标
		 * @param z 粒子初始Z坐标
		 * @param velocityX 粒子初始X方向速度
		 * @param velocityY 粒子初始Y方向速度
		 * @param velocityZ 粒子初始Z方向速度
		 * @return 创建的粒子实例
		 */
		@Override
		public Particle createParticle(CustomTextureParticleEffect effect, ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
			// 创建粒子实例，传入配置的 scale 和 rotation
			return new CustomTextureParticle(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider, effect, scale, rotation);
		}
	}
}

