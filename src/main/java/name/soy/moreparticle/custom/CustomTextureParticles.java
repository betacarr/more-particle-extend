package name.soy.moreparticle.custom;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import name.soy.moreparticle.MoreParticle;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * 自定义材质粒子管理器
 * 
 * 负责从配置文件中读取粒子定义，并注册相应的粒子类型。
 * 配置文件位于 config/moreparticle/custom_particles.json，格式如下：
 * <pre>
 * {
 *   "particles": [
 *     {
 *       "id": "soy:custom_particle",  // 粒子的命名空间ID
 *       "scale": 0.6,                  // 粒子缩放比例（建议 0.2-2.0）
 *       "rotation": 180.0              // 旋转速度（度/秒），0表示不旋转，正值顺时针，负值逆时针
 *     }
 *   ]
 * }
 * </pre>
 * 
 * 每个粒子定义会：
 * 1. 在服务端注册为 ParticleType，供 /particle 指令使用
 * 2. 在客户端创建对应的粒子工厂，用于渲染
 * 3. 配置信息（scale、rotation）会传递给每个粒子实例
 */
public final class CustomTextureParticles {

	/** 配置文件所在文件夹（相对于 .minecraft/config/） */
	private static final String CONFIG_FOLDER = "moreparticle";
	/** 配置文件名 */
	private static final String CONFIG_FILE = "custom_particles.json";
	/** GSON解析器（虽然当前未直接使用，但保留用于未来扩展） */
	private static final Gson GSON = new Gson();

	/** 
	 * 已注册的粒子类型映射表
	 * Key: 粒子的 Identifier（如 "soy:custom_particle"）
	 * Value: 对应的 ParticleType 实例
	 */
	private static final Map<Identifier, ParticleType<CustomTextureParticleEffect>> REGISTERED_TYPES = new LinkedHashMap<>();
	
	/** 
	 * 粒子类型到定义的映射表
	 * Key: ParticleType 实例
	 * Value: 该粒子类型的配置信息（包含 id、scale、rotation）
	 */
	private static final Map<ParticleType<?>, ParticleDefinition> TYPE_TO_DEFINITION = new IdentityHashMap<>();

	/** 
	 * 默认配置文件内容
	 * 当配置文件不存在时，会自动创建此默认配置
	 * 包含一个示例粒子定义：soy:custom_particle
	 */
	private static final String DEFAULT_CONFIG = """
		{
		  "particles": [
		    {
		      "id": "soy:custom_particle",
		      "scale": 0.6,
		      "rotation": 0.0
		    }
		  ]
		}
		""";

	/** 私有构造函数，防止实例化（工具类） */
	private CustomTextureParticles() {
	}

	/**
	 * 加载配置文件并注册所有定义的粒子类型
	 * 
	 * 此方法应在模组初始化时调用（MoreParticle.onInitialize）。
	 * 流程：
	 * 1. 从 config/moreparticle/custom_particles.json 读取粒子定义列表
	 * 2. 为每个定义注册一个 ParticleType
	 * 3. 将类型和定义存入映射表，供客户端查询使用
	 */
	public static void loadAndRegister() {
		List<ParticleDefinition> definitions = readDefinitions();
		for (ParticleDefinition def : definitions) {
			// 避免重复注册相同的粒子ID
			if (REGISTERED_TYPES.containsKey(def.id())) {
				continue;
			}
			// 注册粒子类型
			ParticleType<CustomTextureParticleEffect> type = register(def.id());
			// 保存映射关系
			REGISTERED_TYPES.put(def.id(), type);
			TYPE_TO_DEFINITION.put(type, def);
		}
	}

	/**
	 * 注册一个粒子类型到游戏注册表
	 * 
	 * @param id 粒子的 Identifier（如 "soy:custom_particle"）
	 * @return 注册后的 ParticleType 实例
	 */
	private static ParticleType<CustomTextureParticleEffect> register(Identifier id) {
		return MoreParticle.register(
			id,
			CustomTextureParticleEffect.PARAMETERS_FACTORY,  // 用于解析 /particle 指令中的参数
			CustomTextureParticleEffect::createCodec         // 用于序列化/反序列化粒子效果数据
		);
	}

	/**
	 * 从配置文件中读取粒子定义列表
	 * 
	 * 配置文件路径：.minecraft/config/moreparticle/custom_particles.json
	 * 
	 * 如果配置文件不存在，会自动创建默认配置。
	 * 如果配置文件格式错误或解析失败，返回空列表（不会导致崩溃）。
	 * 
	 * @return 粒子定义列表，如果读取失败或配置文件为空则返回空列表
	 */
	private static List<ParticleDefinition> readDefinitions() {
		// 获取配置文件路径
		Path configDir = FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FOLDER);
		Path configFile = configDir.resolve(CONFIG_FILE);
		try {
			// 如果配置目录不存在，创建它
			if (Files.notExists(configDir)) {
				Files.createDirectories(configDir);
			}
			// 如果配置文件不存在，创建默认配置
			if (Files.notExists(configFile)) {
				Files.writeString(configFile, DEFAULT_CONFIG, StandardCharsets.UTF_8);
			}
			// 读取并解析配置文件
			try (Reader reader = Files.newBufferedReader(configFile, StandardCharsets.UTF_8)) {
				JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
				JsonArray array = root.getAsJsonArray("particles");
				// 如果 particles 数组为空或不存在，返回空列表
				if (array == null || array.size() == 0) {
					return Collections.emptyList();
				}
				// 解析每个粒子定义
				List<ParticleDefinition> defs = new ArrayList<>();
				for (JsonElement element : array) {
					// 跳过非对象类型的元素
					if (!element.isJsonObject()) continue;
					JsonObject obj = element.getAsJsonObject();
					// 必须有 id 字段，否则跳过
					if (!obj.has("id")) continue;
					
					// 读取必需字段：id
					String idRaw = obj.get("id").getAsString();
					// 读取可选字段：scale（默认 0.5）
					float scale = obj.has("scale") ? obj.get("scale").getAsFloat() : 0.5f;
					// 读取可选字段：rotation（默认 0.0，即不旋转）
					float rotation = obj.has("rotation") ? obj.get("rotation").getAsFloat() : 0.0f;
					
					try {
						// 验证 ID 格式是否合法（namespace:path）
						Identifier id = new Identifier(idRaw);
						// 创建粒子定义并加入列表
						defs.add(new ParticleDefinition(id, scale, rotation));
					} catch (Exception ignored) {
						// 如果 ID 格式不合法，静默跳过（不输出错误日志）
						// 这允许用户保留一些注释或测试条目而不影响其他粒子
					}
				}
				return defs;
			}
		} catch (IOException e) {
			// 文件读写错误，打印堆栈并返回空列表
			e.printStackTrace();
		}
		return Collections.emptyList();
	}

	/**
	 * 获取所有已注册的粒子类型
	 * 
	 * @return 不可修改的粒子类型集合
	 */
	public static Collection<ParticleType<CustomTextureParticleEffect>> getTypes() {
		return Collections.unmodifiableCollection(REGISTERED_TYPES.values());
	}

	/**
	 * 根据粒子类型获取其定义信息
	 * 
	 * @param type 粒子类型
	 * @return 如果找到定义则返回 Optional.of(定义)，否则返回 Optional.empty()
	 */
	public static Optional<ParticleDefinition> getDefinition(ParticleType<?> type) {
		return Optional.ofNullable(TYPE_TO_DEFINITION.get(type));
	}

	/**
	 * 获取所有粒子类型和定义的配对列表
	 * 
	 * 主要用于客户端注册粒子工厂时遍历所有定义。
	 * 
	 * @return 粒子类型和定义的配对列表
	 */
	public static List<TypedDefinition> getTypedDefinitions() {
		List<TypedDefinition> list = new ArrayList<>();
		TYPE_TO_DEFINITION.forEach((type, definition) -> list.add(new TypedDefinition((ParticleType<CustomTextureParticleEffect>) type, definition)));
		return list;
	}

	/**
	 * 粒子定义记录类
	 * 
	 * @param id 粒子的 Identifier（如 "soy:custom_particle"）
	 * @param scale 粒子缩放比例（建议 0.2-2.0）
	 * @param rotation 旋转速度（度/秒），0表示不旋转，正值顺时针，负值逆时针
	 */
	public record ParticleDefinition(Identifier id, float scale, float rotation) {
	}

	/**
	 * 粒子类型和定义的配对记录类
	 * 
	 * 用于在客户端注册粒子工厂时同时传递类型和定义信息。
	 * 
	 * @param type 粒子类型
	 * @param definition 粒子定义
	 */
	public record TypedDefinition(ParticleType<CustomTextureParticleEffect> type, ParticleDefinition definition) {
	}
}

