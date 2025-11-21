package name.soy.moreparticle.lcolor;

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
 * 生命周期颜色粒子效果参数类
 * 
 * 实现 ParticleEffect 接口，用于在服务端和客户端之间传递粒子参数。
 * 
 * 此粒子类型支持设置颜色和生命周期控制。
 * 粒子会使用自定义的生命周期，并在生命周期结束时自动消失。
 * 
 * 粒子参数（通过 /particle 指令传入）：
 * 1. color：颜色值（ARGB 格式的整数，如 0x00FF00FF 表示红色）
 * 2. life：基础存活时间（游戏刻数）
 * 3. rand：随机附加存活时间（游戏刻数），实际存活时间为 life + [0, rand-1]
 * 
 * 示例指令：/particle soy:life_color_particle ~ ~ ~ 0 0 0 0 10 normal 16777215 40 10
 *         其中 16777215 是颜色（白色），40 是基础生命值，10 是随机附加值
 *         实际存活时间为 40 + [0,9] = 40 到 49 游戏刻（2.0 到 2.45 秒）
 * 
 * 这是 ColorEffect 的增强版本，增加了生命周期控制功能。
 */
@AllArgsConstructor
@ToString
public class LifedColorEffect implements ParticleEffect {
	/** 粒子类型实例（在 register() 中初始化） */
	public static ParticleType<LifedColorEffect> type;
	
	/**
	 * 注册生命周期颜色粒子类型到游戏注册表
	 * 
	 * 此方法应在模组初始化时调用（MoreParticle.onInitialize）。
	 * 
	 * @return 注册后的粒子类型实例
	 */
	public static ParticleType<LifedColorEffect> register(){
		type = MoreParticle.register(
				new Identifier("soy", "life_color_particle"),  // 粒子ID：soy:life_color_particle
				LifedColorEffect.PARAMETERS_FACTORY,           // 参数工厂（用于解析指令）
				(particleType) -> LifedColorEffect.CODEC       // 编解码器（用于序列化）
		);
		return type;
	}
	
	/**
	 * 粒子效果的编解码器
	 * 
	 * 用于将粒子效果序列化为 JSON（如数据包中的粒子定义）或从 JSON 反序列化。
	 * 包含三个字段：color（颜色值）、life（基础生命值）、rand（随机附加值）
	 */
	public static final Codec<LifedColorEffect> CODEC = RecordCodecBuilder.create(instance ->
			instance.group(
					Codec.INT.fieldOf("color").forGetter(e -> e.color),
					Codec.INT.fieldOf("life").forGetter(e -> e.life),
					Codec.INT.fieldOf("rand").forGetter(e -> e.rand)
			).apply(instance, LifedColorEffect::new));
	
	/**
	 * 粒子效果参数工厂
	 * 
	 * 用于从 /particle 指令字符串或网络数据包中解析粒子参数。
	 * 
	 * 指令格式：/particle soy:life_color_particle <x> <y> <z> <dx> <dy> <dz> <speed> <count> <mode> <color> <life> <rand>
	 * 例如：/particle soy:life_color_particle ~ ~ ~ 0 0 0 0 10 normal 16777215 40 10
	 */
	public static final Factory<LifedColorEffect> PARAMETERS_FACTORY = new Factory<LifedColorEffect>() {
		/**
		 * 从 /particle 指令字符串中解析粒子参数
		 * 
		 * @param particleType 粒子类型
		 * @param stringReader 字符串读取器（指向指令参数部分）
		 * @return 解析后的粒子效果参数
		 * @throws CommandSyntaxException 如果解析失败（格式错误）
		 */
		public LifedColorEffect read(ParticleType<LifedColorEffect> particleType, StringReader stringReader) throws CommandSyntaxException {
			int color, life, rand;
			// 跳过空格分隔符
			stringReader.expect(' ');
			// 读取颜色值（整数）
			color = stringReader.readInt();
			// 跳过空格分隔符
			stringReader.expect(' ');
			// 读取基础生命值（整数）
			life = stringReader.readInt();
			// 跳过空格分隔符
			stringReader.expect(' ');
			// 读取随机附加值（整数）
			rand = stringReader.readInt();
			// 创建并返回粒子效果参数对象
			return new LifedColorEffect(color, life, rand);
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
		public LifedColorEffect read(ParticleType<LifedColorEffect> particleType, PacketByteBuf packetByteBuf) {
			// 从数据包中按顺序读取三个整数：color, life, rand
			return new LifedColorEffect(packetByteBuf.readInt(), packetByteBuf.readInt(), packetByteBuf.readInt());
		}
	};
	
	/** 颜色值（ARGB 格式的整数，0x00RRGGBB） */
	int color;
	/** 基础存活时间（游戏刻数） */
	int life;
	/** 随机附加存活时间（游戏刻数），实际存活时间为 life + [0, rand-1] */
	int rand;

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
		// 按顺序写入三个整数：color, life, rand
		buf.writeInt(color);
		buf.writeInt(life);
		buf.writeInt(rand);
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
