import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.util.Scanner;

/**
 * 宠物岛马戏团正式入口：控制台主循环。
 */
public class Main {

	public static void main(String[] args) {
		宠物名录 名录 = 宠物岛数据.创建初始名录();
		游戏状态 状态 = new 游戏状态();
		表演服务 表演服务 = new 表演服务(名录, 状态);
		经营服务 经营服务 = new 经营服务(名录, 状态);
		存档服务 存档 = new 存档服务();
		控制台视图 视图 = new 控制台视图();

		try (Scanner sc = new Scanner(System.in)) {
			输入工具 输入 = new 输入工具(sc);
			游戏控制器 控制器 = new 游戏控制器(视图, 输入, 名录, 状态,
					表演服务, 经营服务, 存档);

			视图.显示欢迎();
			try {
				while (true) {
					try {
						视图.显示菜单(状态);
						String 指令 = 输入.读取指令();
						控制器.执行(指令);
						if (状态.赛季结束()) {
							视图.显示消息("10 天赛季结束，开始结算。");
							break;
						}
					} catch (退出游戏异常 e) {
						视图.显示退出(e.getMessage());
						break;
					} catch (NoSuchFileException e) {
						视图.显示错误("读档失败：存档文件不存在 - " + e.getFile());
					} catch (AccessDeniedException e) {
						视图.显示错误("存档/读档失败：没有访问权限 - " + e.getFile());
					} catch (IOException e) {
						视图.显示错误("存档/读档失败：" + e.getMessage());
					} catch (宠物岛异常 e) {
						视图.显示错误(e.getMessage());
					} catch (RuntimeException e) {
						视图.显示意外错误(e);
					} finally {
						输入.清理当前行();
					}
				}
			} finally {
				视图.显示赛季总结(名录, 状态);
			}
		}
	}
}
