import java.io.IOException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Consumer;

/**
 * 图形界面的命令试验台。
 * 只解析文本并调用现有服务层，不依赖 Swing，便于无头环境自检。
 */
public class 命令试验台 {
	private final 宠物名录 名录;
	private final 游戏状态 状态;
	private final 表演服务 表演服务;
	private final 经营服务 经营服务;
	private final 存档服务 存档;
	private final Consumer<String> 日志;

	public 命令试验台(宠物名录 名录, 游戏状态 状态, 表演服务 表演服务,
			经营服务 经营服务, 存档服务 存档, Consumer<String> 日志) {
		this.名录 = 名录;
		this.状态 = 状态;
		this.表演服务 = 表演服务;
		this.经营服务 = 经营服务;
		this.存档 = 存档;
		this.日志 = 日志;
	}

	public void 执行(String 文本) throws 退出游戏异常, IOException {
		if (文本 == null || 文本.isBlank()) {
			throw new 宠物岛异常("命令不能为空。");
		}
		try (Scanner 行 = new Scanner(文本)) {
			if (!行.hasNext()) {
				throw new 宠物岛异常("命令不能为空。");
			}
			String 指令 = 行.next().toUpperCase(Locale.ROOT);
			switch (指令) {
				case "A" -> 列出(名录.按编号排序(), "按编号顺序");
				case "B" -> 列出(名录.按魅力值排序(), "按魅力值顺序");
				case "C" -> {
					int 编号 = 读取编号(行, 指令);
					宠物 目标 = 名录.查找(编号);
					日志.accept(目标.toString());
					日志.accept(目标.介绍());
				}
				case "D" -> {
					int 编号 = 读取编号(行, 指令);
					表演结果 结果 = 表演服务.单独表演(编号);
					宠物 目标 = 名录.查找(编号);
					日志.accept("[演出] " + 目标.get宠物名称() + " 单独表演：" + 结果.描述()
							+ "（魅力 +" + 结果.发起者魅力增量() + "）");
				}
				case "E" -> {
					int 编号1 = 读取编号(行, 指令);
					int 编号2 = 读取编号(行, 指令);
					表演结果 结果 = 表演服务.合作表演(编号1, 编号2);
					宠物 宠物1 = 名录.查找(编号1);
					宠物 宠物2 = 名录.查找(编号2);
					日志.accept("[演出] " + 宠物1.get宠物名称() + " 与 " + 宠物2.get宠物名称()
						+ "：" + 结果.描述() + "（魅力 +" + 结果.发起者魅力增量()
						+ "/+" + 结果.合作者魅力增量() + "）");
				}
				case "F" -> throw new 退出游戏异常("命令试验台选择退出。");
				case "G" -> 日志.accept(经营服务.喂食());
				case "H" -> {
					int 编号 = 读取编号(行, 指令);
					日志.accept(经营服务.训练(编号));
				}
				case "I" -> {
					日志.accept(经营服务.结束一天());
					if (状态.赛季结束()) {
						throw new 退出游戏异常("10 天赛季结束。");
					}
				}
				case "J" -> {
					存档.保存(状态, 名录);
					日志.accept("存档成功：" + 存档.get存档路径().toAbsolutePath());
				}
				case "K" -> {
					存档.载入(状态, 名录);
					日志.accept("读档成功：" + 存档.get存档路径().toAbsolutePath());
				}
				default -> throw new 未知指令异常(指令);
			}
		}
	}

	private void 列出(List<宠物> 列表, String 标题) {
		日志.accept("--- " + 标题 + " ---");
		for (宠物 宠物 : 列表) {
			日志.accept(宠物.toString());
		}
	}

	private int 读取编号(Scanner 行, String 指令) {
		if (!行.hasNext()) {
			throw new 宠物岛异常("命令 " + 指令 + " 缺少宠物编号。");
		}
		try {
			return 行.nextInt();
		} catch (InputMismatchException e) {
			行.nextLine();
			throw e;
		}
	}
}
