import java.awt.Image;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;

/**
 * 无头回归自检：不启动窗口，覆盖领域、服务、存档、命令试验台和资源加载。
 * 在 JAR 之外运行，用于 CI 验证 JAR 内的 /assets 资源。
 */
public class SelfCheck {
	private static int 失败;

	public static void main(String[] args) throws Exception {
		System.out.println("== Pet Island Circus SelfCheck ==");

		宠物名录 名录 = 宠物岛数据.创建初始名录();
		检查("初始宠物 20 只", 名录.数量() == 20);

		主题配色 浅 = 主题配色.浅色;
		主题配色 深 = 主题配色.深色;
		检查("主题取反", 主题配色.取反(浅) == 深 && 主题配色.取反(深) == 浅);
		检查("体力颜色", 浅.体力色(80) == 浅.成功()
				&& 浅.体力色(50) == 浅.警告() && 浅.体力色(10) == 浅.危险());

		List<String> 资源 = new ArrayList<>();
		资源.add("assets/icon.png");
		资源.add("assets/banner.png");
		String[] 宠物 = { "monkey", "macaque", "dog", "horse", "elephant", "dolphin",
				"cat", "rabbit", "mandarin_duck", "myna", "parrot", "penguin",
				"lizard", "chameleon" };
		for (String 名称 : 宠物) {
			资源.add("assets/pets/" + 名称 + ".png");
		}
		for (String 路径 : 资源) {
			try {
				Image 图片 = 资源加载器.读取(路径);
				boolean 正确 = 图片 != null && 图片.getWidth(null) > 0 && 图片.getHeight(null) > 0;
				检查("资源 " + 路径, 正确);
			} catch (IOException e) {
				检查("资源 " + 路径 + "（" + e.getMessage() + "）", false);
			}
		}

		游戏状态 状态 = new 游戏状态();
		表演服务 表演 = new 表演服务(名录, 状态);
		经营服务 经营 = new 经营服务(名录, 状态);
		Path 存档路径 = Files.createTempFile("petisland-selfcheck-", ".txt");
		存档服务 存档 = new 存档服务(存档路径);
		命令试验台 台 = new 命令试验台(名录, 状态, 表演, 经营, 存档, 消息 -> {
		});

		try {
			台.执行("C abc");
			检查("C abc 触发 InputMismatchException", false);
		} catch (InputMismatchException e) {
			检查("C abc 触发 InputMismatchException", true);
		}

		检查异常("X 触发未知指令", () -> 台.执行("X"), 未知指令异常.class);
		检查异常("C 99 触发编号越界", () -> 台.执行("C 99"), 宠物编号越界异常.class);
		检查异常("D 17 触发无表演能力", () -> 台.执行("D 17"), 宠物无表演能力异常.class);
		检查异常("E 1 1 触发自我合作", () -> 台.执行("E 1 1"), 自我合作异常.class);
		检查异常("F 触发退出游戏", () -> 台.执行("F"), 退出游戏异常.class);

		int 行动点前 = 状态.get剩余行动点();
		台.执行("E 1 2");
		检查("合作表演扣行动点", 状态.get剩余行动点() == 行动点前 - 1);

		表演.单独表演(1);
			int 魅力 = 名录.查找(1).get魅力值();
		存档.保存(状态, 名录);
		表演.单独表演(1);
		存档.载入(状态, 名录);
		检查("存档/读档恢复魅力", 名录.查找(1).get魅力值() == 魅力);
		Files.deleteIfExists(存档路径);

		游戏状态 体力状态 = new 游戏状态();
		宠物名录 体力名录 = 宠物岛数据.创建初始名录();
		表演服务 体力表演 = new 表演服务(体力名录, 体力状态);
		体力表演.合作表演(1, 2);
		体力表演.合作表演(1, 2);
		检查异常("体力不足异常", () -> 体力表演.合作表演(1, 2), 体力不足异常.class);

		游戏状态 行动状态 = new 游戏状态();
		宠物名录 行动名录 = 宠物岛数据.创建初始名录();
		表演服务 行动表演 = new 表演服务(行动名录, 行动状态);
		行动表演.单独表演(1);
		行动表演.单独表演(1);
		行动表演.单独表演(1);
		检查异常("行动点不足异常", () -> 行动表演.单独表演(1), 行动点不足异常.class);

		if (失败 > 0) {
			System.out.println("SELF_CHECK_FAILED=" + 失败);
			System.exit(1);
		}
		System.out.println("SELF_CHECK_OK");
	}

	private static void 检查(String 名称, boolean 通过) {
		System.out.println((通过 ? "[PASS] " : "[FAIL] ") + 名称);
		if (!通过) {
			失败++;
		}
	}

	private static void 检查异常(String 名称, 可执行 动作, Class<? extends Throwable> 类型) {
		try {
			动作.执行();
			检查(名称, false);
		} catch (Throwable e) {
			检查(名称 + " -> " + e.getClass().getSimpleName(), 类型.isInstance(e));
		}
	}

	@FunctionalInterface
	private interface 可执行 {
		void 执行() throws Exception;
	}
}
