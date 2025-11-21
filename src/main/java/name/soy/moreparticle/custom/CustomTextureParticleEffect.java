package name.soy.moreparticle.custom;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;

/**
 * 自定义材质粒子效果参数类
 * 
 * 实现 ParticleEffect 接口，用于在服务端和客户端之间传递粒子参数。
 * 
 * 粒子参数（通过 /particle 指令传入）：
 * 1. color：颜色值（ARGB 格式的整数，如 0x00FF00FF 表示红色）
 * 2. life：基础存活时间（游戏刻数）
 * 3. rand：随机附加存活时间（游戏刻数），实际存活时间为 life + [0, rand-1]
 * 
 * 示例指令：/particle soy:custom_particle ~ ~ ~ 0 0 0 0 10 16777215 40 10
 *         其中 16777215 是颜色（白色），40 是基础生命值，10 是随机附加值
 */
@Getter
@RequiredArgsConstructor
public class CustomTextureParticleEffect implements ParticleEffect {

	/**
	 * 粒子效果参数工厂
	 * 
	 * 用于从 /particle 指令字符串或网络数据包中解析粒子参数。
	 * 
	 * 指令格式：/particle <粒子ID> <x> <y> <z> <dx> <dy> <dz> <speed> <count> <mode> <color> <life> <rand>
	 * 例如：/particle soy:custom_particle ~ ~ ~ 0 0 0 0 10 normal 16777215 40 10
	 */
	public static final Factory<CustomTextureParticleEffect> PARAMETERS_FACTORY = new Factory<>() {
		/**
		 * 从 /particle 指令字符串中解析粒子参数
		 * 
		 * @param type 粒子类型
		 * @param reader 字符串读取器（指向指令参数部分）
		 * @return 解析后的粒子效果参数
		 * @throws CommandSyntaxException 如果解析失败（格式错误）
		 */
		@Override
		public CustomTextureParticleEffect read(ParticleType<CustomTextureParticleEffect> type, StringReader reader) throws CommandSyntaxException {
			// 跳过空格分隔符
			reader.expect(' ');
			// 读取颜色值（整数）
			int color = reader.readInt();
			// 跳过空格分隔符
			reader.expect(' ');
			// 读取基础生命值（整数）
			int life = reader.readInt();
			// 跳过空格分隔符
			reader.expect(' ');
			// 读取随机附加值（整数）
			int rand = reader.readInt();
			// 创建并返回粒子效果参数对象
			return new CustomTextureParticleEffect(type, color, life, rand);
		}

		/**
		 * 从网络数据包中读取粒子参数
		 * 
		 * 用于客户端接收服务端发送的粒子数据。
		 * 
		 * @param type 粒子类型
		 * @param buf 网络数据包缓冲区
		 * @return 解析后的粒子效果参数
		 */
		@Override
		public CustomTextureParticleEffect read(ParticleType<CustomTextureParticleEffect> type, PacketByteBuf buf) {
			// 从数据包中按顺序读取三个整数：color, life, rand
			return new CustomTextureParticleEffect(type, buf.readInt(), buf.readInt(), buf.readInt());
		}
	};

	/** 粒子类型 */
	private final ParticleType<CustomTextureParticleEffect> type;
	/** 颜色值（ARGB 格式的整数，0x00RRGGBB） */
	private final int color;
	/** 基础存活时间（游戏刻数） */
	private final int life;
	/** 随机附加存活时间（游戏刻数），实际存活时间为 life + [0, rand-1] */
	private final int rand;

	/**
	 * 获取粒子类型
	 * 
	 * @return 粒子类型
	 */
	@Override
	public ParticleType<CustomTextureParticleEffect> getType() {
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
	 * @return 粒子类型的字符串表示
	 */
	@Override
	public String asString() {
		return type.toString();
	}

	/**
	 * 创建粒子效果的编解码器
	 * 
	 * 用于将粒子效果序列化为 JSON（如数据包中的粒子定义）或从 JSON 反序列化。
	 * 
	 * @param type 粒子类型（用于构造粒子效果对象）
	 * @return 编解码器实例
	 */
	public static Codec<CustomTextureParticleEffect> createCodec(final ParticleType<CustomTextureParticleEffect> type) {
		return RecordCodecBuilder.create(instance -> instance.group(
			// 定义 color 字段的编解码规则
			Codec.INT.fieldOf("color").forGetter(CustomTextureParticleEffect::getColor),
			// 定义 life 字段的编解码规则
			Codec.INT.fieldOf("life").forGetter(CustomTextureParticleEffect::getLife),
			// 定义 rand 字段的编解码规则
			Codec.INT.fieldOf("rand").forGetter(CustomTextureParticleEffect::getRand)
		).apply(instance, (color, life, rand) -> new CustomTextureParticleEffect(type, color, life, rand)));
	}
}

