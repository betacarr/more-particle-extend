package name.soy.moreparticle.color;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.ToString;
import name.soy.moreparticle.MoreParticle;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.Identifier;

/**
 * 简单颜色粒子效果参数类
 * 
 * 实现 ParticleEffect 接口，用于在服务端和客户端之间传递粒子参数。
 * 
 * 此粒子类型只支持设置颜色，不支持生命周期控制。
 * 粒子会使用默认的生命周期和动画行为。
 * 
 * 粒子参数（通过 /particle 指令传入）：
 * - color：颜色值（ARGB 格式的整数，如 0x00FF00FF 表示红色）
 * 
 * 示例指令：/particle soy:color_particle ~ ~ ~ 0 0 0 0 10 16777215
 *         其中 16777215 是颜色（白色）
 * 
 * 如果需要控制生命周期，请使用 life_color_particle。
 */
@AllArgsConstructor
@ToString
public class ColorEffect implements ParticleEffect {
	/** 粒子类型实例（在 register() 中初始化） */
	public static ParticleType<ColorEffect> type;

	/**
	 * 注册颜色粒子类型到游戏注册表
	 * 
	 * 此方法应在模组初始化时调用（MoreParticle.onInitialize）。
	 * 
	 * @return 注册后的粒子类型实例
	 */
	public static ParticleType<ColorEffect> register(){
		type = MoreParticle.register(
				new Identifier("soy", "color_particle"),  // 粒子ID：soy:color_particle
				ColorEffect.PARAMETERS_FACTORY,           // 参数工厂（用于解析指令）
				(particleType) -> ColorEffect.CODEC       // 编解码器（用于序列化）
		);
		return type;
	}

	/**
	 * 粒子效果的编解码器
	 * 
	 * 用于将粒子效果序列化为 JSON（如数据包中的粒子定义）或从 JSON 反序列化。
	 * 只包含一个字段：color（颜色值）
	 */
	public static final Codec<ColorEffect> CODEC = RecordCodecBuilder.create(instance ->
			instance.group(Codec.INT.fieldOf("color").forGetter(e -> e.color))
					.apply(instance, ColorEffect::new));
	
	/**
	 * 粒子效果参数工厂
	 * 
	 * 用于从 /particle 指令字符串或网络数据包中解析粒子参数。
	 * 
	 * 指令格式：/particle soy:color_particle <x> <y> <z> <dx> <dy> <dz> <speed> <count> <mode> <color>
	 * 例如：/particle soy:color_particle ~ ~ ~ 0 0 0 0 10 normal 16777215
	 */
	public static final ParticleEffect.Factory<ColorEffect> PARAMETERS_FACTORY = new ParticleEffect.Factory<ColorEffect>() {
		/**
		 * 从 /particle 指令字符串中解析粒子参数
		 * 
		 * @param particleType 粒子类型
		 * @param stringReader 字符串读取器（指向指令参数部分）
		 * @return 解析后的粒子效果参数
		 * @throws CommandSyntaxException 如果解析失败（格式错误）
		 */
		public ColorEffect read(ParticleType<ColorEffect> particleType, StringReader stringReader) throws CommandSyntaxException {
			// 跳过空格分隔符
			stringReader.expect(' ');
			// 读取颜色值（整数）并创建粒子效果参数对象
			return new ColorEffect(stringReader.readInt());
		}

		/**
		 * 从网络数据包中读取粒子参数
		 * 
		 * 用于客户端接收服务端发送的粒子数据。
		 * 
		 * @param particleType 粒子类型
		 * @param packetByteBuf 网络数据包缓冲区
		 * @return 解析后的粒子效果参数
		 */
		public ColorEffect read(ParticleType<ColorEffect> particleType, PacketByteBuf packetByteBuf) {
			// 从数据包中读取颜色值（整数）并创建粒子效果参数对象
			return new ColorEffect(packetByteBuf.readInt());
		}
	};
	
	/** 颜色值（ARGB 格式的整数，0x00RRGGBB） */
	int color;

	/**
	 * 获取粒子类型
	 * 
	 * @return 粒子类型
	 */
	@Override
	public ParticleType<?> getType() {
		return type;
	}

	/**
	 * 将粒子参数写入网络数据包
	 * 
	 * 用于服务端向客户端发送粒子数据。
	 * 
	 * @param buf 网络数据包缓冲区
	 */
	@Override
	public void write(PacketByteBuf buf) {
		// 写入颜色值（整数）
		buf.writeInt(color);
	}

	/**
	 * 将粒子效果转换为字符串表示
	 * 
	 * 主要用于调试和日志输出。
	 * 
	 * @return 粒子效果的字符串表示（由 @ToString 注解生成）
	 */
	@Override
	public String asString() {
		return toString();
	}
}
