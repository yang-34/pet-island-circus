import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 纯 JDK 文本存档服务。
 * 读档先完整解析并校验快照，全部通过后才覆盖当前游戏状态。
 */
public class 存档服务 {
	public static final String 存档版本 = "宠物岛马戏团存档 v1";
	public static final String 默认存档文件名 = "宠物岛存档.txt";

	private final Path 存档路径;

	public 存档服务() {
		this(Path.of(默认存档文件名));
	}

	public 存档服务(Path 存档路径) {
		this.存档路径 = Objects.requireNonNull(存档路径, "存档路径不能为空。");
	}

	public Path get存档路径() {
		return 存档路径;
	}

	public void 保存(游戏状态 状态, 宠物名录 名录) throws IOException {
		List<String> 行 = new ArrayList<>();
		行.add(存档版本);
		行.add("天数=" + 状态.get当前天数());
		行.add("行动点=" + 状态.get剩余行动点());
		行.add("资金=" + 状态.get资金());
		行.add("观众人气=" + 状态.get观众人气());
		行.add("当日表演次数=" + 状态.get当日表演次数());
		行.add("宠物数量=" + 名录.数量());
		for (宠物 动物 : 名录.全部()) {
			行.add("宠物=" + 动物.get编号() + "|" + 动物.get魅力值() + "|" + 动物.get体力());
		}
		Files.write(存档路径, 行, StandardCharsets.UTF_8,
				StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
				StandardOpenOption.WRITE);
	}

	public void 载入(游戏状态 状态, 宠物名录 名录) throws IOException {
		List<String> 行;
		try {
			行 = Files.readAllLines(存档路径, StandardCharsets.UTF_8);
		} catch (MalformedInputException e) {
			throw new 存档损坏异常("存档不是有效的 UTF-8 文本。", e);
		}
		游戏存档 存档 = 解析(行, 名录);
		应用(存档, 状态, 名录);
	}

	private 游戏存档 解析(List<String> 行, 宠物名录 名录) {
		if (行.isEmpty()) {
			throw new 存档损坏异常("存档为空。");
		}
		if (!存档版本.equals(行.get(0).trim())) {
			throw new 存档损坏异常("存档版本不匹配或文件头损坏。");
		}

		Map<String, String> 标量 = new HashMap<>();
		List<String> 宠物行 = new ArrayList<>();
		Set<String> 允许字段 = Set.of("天数", "行动点", "资金", "观众人气",
				"当日表演次数", "宠物数量", "宠物");

		for (int i = 1; i < 行.size(); i++) {
			String 原始 = 行.get(i).trim();
			if (原始.isEmpty() || 原始.startsWith("#")) {
				continue;
			}
			int 分隔 = 原始.indexOf('=');
			if (分隔 <= 0) {
				throw new 存档损坏异常("第 " + (i + 1) + " 行格式错误：" + 原始);
			}
			String 键 = 原始.substring(0, 分隔).trim();
			String 值 = 原始.substring(分隔 + 1).trim();
			if (!允许字段.contains(键)) {
				throw new 存档损坏异常("第 " + (i + 1) + " 行包含未知字段：" + 键);
			}
			if ("宠物".equals(键)) {
				宠物行.add(值);
			} else if (标量.putIfAbsent(键, 值) != null) {
				throw new 存档损坏异常("字段重复：" + 键);
			}
		}

		int 天数 = 读取整数(标量, "天数");
		int 行动点 = 读取整数(标量, "行动点");
		int 资金 = 读取整数(标量, "资金");
		int 观众人气 = 读取整数(标量, "观众人气");
		int 当日表演次数 = 读取整数(标量, "当日表演次数");
		int 宠物数量 = 读取整数(标量, "宠物数量");

		if (天数 < 1 || 天数 > 游戏状态.赛季天数) {
			throw new 存档损坏异常("天数超出范围：" + 天数);
		}
		if (行动点 < 0 || 行动点 > 游戏状态.每日行动点) {
			throw new 存档损坏异常("行动点超出范围：" + 行动点);
		}
		if (资金 < 0) {
			throw new 存档损坏异常("资金不能为负数：" + 资金);
		}
		if (观众人气 < 0) {
			throw new 存档损坏异常("观众人气不能为负数：" + 观众人气);
		}
		if (当日表演次数 < 0 || 当日表演次数 > 游戏状态.每日行动点) {
			throw new 存档损坏异常("当日表演次数超出范围：" + 当日表演次数);
		}
		if (宠物数量 != 名录.数量()) {
			throw new 存档损坏异常("宠物数量不匹配：存档 " + 宠物数量
					+ " 只，当前图鉴 " + 名录.数量() + " 只。");
		}
		if (宠物行.size() != 宠物数量) {
			throw new 存档损坏异常("宠物记录数量不正确：声明 " + 宠物数量
					+ " 条，实际 " + 宠物行.size() + " 条。");
		}

		Map<Integer, 游戏存档.宠物快照> 快照 = new LinkedHashMap<>();
		for (String 值 : 宠物行) {
			String[] 部分 = 值.split("\\|", -1);
			if (部分.length != 3) {
				throw new 存档损坏异常("宠物记录格式错误：" + 值);
			}
			int 编号 = 读取整数(部分[0], "宠物编号");
			int 魅力值 = 读取整数(部分[1], "宠物魅力值");
			int 体力 = 读取整数(部分[2], "宠物体力");
			if (编号 <= 0) {
				throw new 存档损坏异常("宠物编号必须为正整数：" + 编号);
			}
			if (魅力值 < 0) {
				throw new 存档损坏异常("宠物魅力值不能为负数：" + 魅力值);
			}
			if (体力 < 0 || 体力 > 100) {
				throw new 存档损坏异常("宠物体力超出 0-100 范围：" + 体力);
			}
			if (快照.put(编号, new 游戏存档.宠物快照(编号, 魅力值, 体力)) != null) {
				throw new 存档损坏异常("宠物编号重复：" + 编号);
			}
		}

		Set<Integer> 当前编号 = new HashSet<>();
		for (宠物 动物 : 名录.全部()) {
			当前编号.add(动物.get编号());
		}
		if (!当前编号.equals(快照.keySet())) {
			throw new 存档损坏异常("存档中的宠物编号与当前图鉴不一致。");
		}

		return new 游戏存档(天数, 行动点, 资金, 观众人气, 当日表演次数,
				new ArrayList<>(快照.values()));
	}

	private int 读取整数(Map<String, String> 标量, String 字段) {
		String 值 = 标量.get(字段);
		if (值 == null) {
			throw new 存档损坏异常("缺少字段：" + 字段);
		}
		return 读取整数(值, 字段);
	}

	private int 读取整数(String 值, String 字段) {
		try {
			return Integer.parseInt(值);
		} catch (NumberFormatException e) {
			throw new 存档损坏异常("字段「" + 字段 + "」不是整数：" + 值, e);
		}
	}

	private void 应用(游戏存档 存档, 游戏状态 状态, 宠物名录 名录) {
		状态.应用存档(存档.天数(), 存档.行动点(), 存档.资金(),
				存档.观众人气(), 存档.当日表演次数());
		for (游戏存档.宠物快照 快照 : 存档.宠物列表()) {
			宠物 动物 = 名录.查找(快照.编号());
			动物.应用存档快照(快照.魅力值(), 快照.体力());
		}
		状态.记录日志("读档成功：" + 存档路径.getFileName());
	}
}
