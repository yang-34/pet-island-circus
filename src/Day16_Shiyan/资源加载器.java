import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

/**
 * 插画资源加载器。
 * 优先读取类路径 /assets/...，读不到再回退当前工作目录下的 assets/。
 * 缺失或读取失败返回 null，由界面绘制主题化占位徽章。
 */
public final class 资源加载器 {
	private static final Map<String, Image> 图片缓存 = new HashMap<>();
	private static final Set<String> 缺失缓存 = new HashSet<>();

	private 资源加载器() {
	}

	public static Image 窗口图标() {
		return 读取或空("assets/icon.png");
	}

	public static Image 横幅() {
		return 读取或空("assets/banner.png");
	}

	public static Image 舞台背景(boolean 深色) {
		return 读取或空(深色 ? "assets/stage_bg_dark.png" : "assets/stage_bg_light.png");
	}

	public static Image 奖杯图标() {
		return 读取或空("assets/trophy.png");
	}

	public static Image 宠物头像(宠物 宠物) {
		return 读取或空(宠物头像路径(宠物));
	}

	public static String 宠物头像路径(宠物 宠物) {
		String 文件名 = switch (宠物.get宠物类型()) {
			case "猴子" -> "monkey.png";
			case "猕猴" -> "macaque.png";
			case "狗狗" -> "dog.png";
			case "马" -> "horse.png";
			case "大象" -> "elephant.png";
			case "海豚" -> "dolphin.png";
			case "猫" -> "cat.png";
			case "兔子" -> "rabbit.png";
			case "鸳鸯" -> "mandarin_duck.png";
			case "八哥" -> "myna.png";
			case "鹦鹉" -> "parrot.png";
			case "企鹅" -> "penguin.png";
			case "蜥蜴" -> "lizard.png";
			case "变色龙" -> "chameleon.png";
			default -> "unknown.png";
		};
		return "assets/pets/" + 文件名;
	}

	/**
	 * 读取图片；文件不存在返回 null，读取过程异常向上抛出。
	 */
	public static Image 读取(String 路径) throws IOException {
		String 规范 = 规范化(路径);
		if (规范.isEmpty()) {
			return null;
		}

		IOException 最后异常 = null;
		try (InputStream 输入 = 资源加载器.class.getResourceAsStream("/" + 规范)) {
			if (输入 != null) {
				try {
					Image 图片 = ImageIO.read(输入);
					if (图片 != null) {
						return 图片;
					}
				} catch (IOException e) {
					最后异常 = e;
				}
			}
		}

		Path 本地 = Path.of(规范);
		if (Files.isRegularFile(本地)) {
			try (InputStream 输入 = Files.newInputStream(本地)) {
				Image 图片 = ImageIO.read(输入);
				if (图片 != null) {
					return 图片;
				}
			} catch (IOException e) {
				最后异常 = e;
			}
		}

		if (最后异常 != null) {
			throw 最后异常;
		}
		return null;
	}

	/**
	 * 界面安全版本：任何缺失或 IOException 都只返回 null，并缓存结果。
	 */
	public static Image 读取或空(String 路径) {
		String 规范 = 规范化(路径);
		if (规范.isEmpty()) {
			return null;
		}
		if (图片缓存.containsKey(规范)) {
			return 图片缓存.get(规范);
		}
		if (缺失缓存.contains(规范)) {
			return null;
		}
		try {
			Image 图片 = 读取(规范);
			if (图片 == null) {
				缺失缓存.add(规范);
				return null;
			}
			图片缓存.put(规范, 图片);
			return 图片;
		} catch (IOException e) {
			缺失缓存.add(规范);
			return null;
		}
	}

	public static void 清空缓存() {
		图片缓存.clear();
		缺失缓存.clear();
	}

	private static String 规范化(String 路径) {
		if (路径 == null) {
			return "";
		}
		String 规范 = 路径.replace('\\', '/').trim();
		while (规范.startsWith("/")) {
			规范 = 规范.substring(1);
		}
		return 规范;
	}
}
