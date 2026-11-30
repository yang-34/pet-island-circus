import java.util.InputMismatchException;
import java.util.Locale;
import java.util.Scanner;

/**
 * 控制台输入工具。
 * 按行读取指令，行内已有参数时直接使用，不再打印多余的分步提示；
 * 需要参数但同行没有时，才逐项提示。
 */
public class 输入工具 {
	private final Scanner sc;
	private Scanner 行扫描器;

	public 输入工具(Scanner sc) {
		this.sc = sc;
	}

	public String 读取指令() throws 退出游戏异常 {
		while (true) {
			关闭行扫描器();
			if (!sc.hasNextLine()) {
				throw new 退出游戏异常("输入结束，游戏自动退出。");
			}
			String 行 = sc.nextLine();
			if (行.isBlank()) {
				System.out.print("请输入指令：");
				continue;
			}
			行扫描器 = new Scanner(行);
			if (!行扫描器.hasNext()) {
				System.out.print("请输入指令：");
				continue;
			}
			return 行扫描器.next().trim().toUpperCase(Locale.ROOT);
		}
	}

	public int 读取编号(String 提示) throws 退出游戏异常 {
		while (true) {
			if (行扫描器 != null && 行扫描器.hasNext()) {
				try {
					return 行扫描器.nextInt();
				} catch (InputMismatchException e) {
					行扫描器.nextLine();
					System.out.println("[错误] 宠物编号必须是整数，请重新输入。");
				}
			}

			关闭行扫描器();
			System.out.print(提示);
			if (!sc.hasNextLine()) {
				throw new 退出游戏异常("输入结束，游戏自动退出。");
			}
			String 行 = sc.nextLine();
			行扫描器 = new Scanner(行);
			if (!行扫描器.hasNext()) {
				System.out.println("[错误] 编号不能为空，请重新输入。");
				continue;
			}
			try {
				return 行扫描器.nextInt();
			} catch (InputMismatchException e) {
				行扫描器.nextLine();
				System.out.println("[错误] 宠物编号必须是整数，请重新输入。");
			}
		}
	}

	/**
	 * 丢弃当前行剩余的 token。主 Scanner 已按整行读取，不会误吞下一行。
	 */
	public void 清理当前行() {
		关闭行扫描器();
	}

	private void 关闭行扫描器() {
		if (行扫描器 != null) {
			行扫描器.close();
			行扫描器 = null;
		}
	}
}
