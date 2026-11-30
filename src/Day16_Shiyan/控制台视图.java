import java.util.List;

/**
 * 控制台视图：只负责输出，不读取输入、不修改游戏状态。
 */
public class 控制台视图 {

	public void 显示欢迎() {
		System.out.println("========================================");
		System.out.println("        宠物岛马戏团 · 10 天赛季");
		System.out.println("========================================");
	}

	public void 显示菜单(游戏状态 状态) {
		System.out.println();
		System.out.println("================ 宠物岛马戏团 ================");
		System.out.println(状态.状态摘要());
		String 最近 = 状态.最近一条日志();
		if (最近 != null) {
			System.out.println("最近：" + 最近);
		}
		System.out.println("----------------------------------------------");
		System.out.println("A  按编号显示宠物列表");
		System.out.println("B  按魅力值显示宠物列表");
		System.out.println("C  查看宠物简介       用法：C 编号");
		System.out.println("D  单独表演           用法：D 编号");
		System.out.println("E  合作表演           用法：E 编号1 编号2");
		System.out.println("F  退出游戏");
		System.out.println("G  喂食               30 资金，全体恢复 30 体力");
		System.out.println("H  训练               用法：H 编号（1 行动点 + 20 资金，恢复 20 体力，魅力 +20）");
		System.out.println("I  结束一天           结算当日收入并恢复全体体力");
		System.out.println("J  存档               保存当前游戏进度");
		System.out.println("K  读档               读取上一次存档");
		System.out.println("==============================================");
		System.out.print("请输入指令：");
	}

	public void 显示宠物列表(List<宠物> 列表, String 标题) {
		System.out.println();
		System.out.println("--- " + 标题 + " ---");
		for (宠物 目标 : 列表) {
			String 定位 = 目标 instanceof 马戏团专属 ? "表演" : "观赏";
			System.out.println(目标 + " [" + 定位 + "]");
		}
	}

	public void 显示宠物介绍(宠物 目标) {
		System.out.println();
		System.out.println(目标);
		System.out.println(目标.介绍());
	}

	public void 显示单人表演(宠物 目标, 表演结果 结果, 游戏状态 状态) {
		System.out.println();
		System.out.println("[演出成功] " + 目标.get宠物名称() + " 完成单独表演");
		System.out.println(结果.描述());
		System.out.println("魅力 +" + 结果.发起者魅力增量() + "；" + 状态.状态摘要());
	}

	public void 显示合作表演(宠物 宠物1, 宠物 宠物2, 表演结果 结果, 游戏状态 状态) {
		System.out.println();
		System.out.println("[演出成功] " + 宠物1.get宠物名称() + " 与 " + 宠物2.get宠物名称()
				+ " 完成合作表演");
		System.out.println(结果.描述());
		System.out.println(宠物1.get宠物名称() + " 魅力 +" + 结果.发起者魅力增量()
				+ "，" + 宠物2.get宠物名称() + " 魅力 +" + 结果.合作者魅力增量());
		System.out.println(状态.状态摘要());
	}

	public void 显示消息(String 消息) {
		System.out.println();
		System.out.println(消息);
	}

	public void 显示错误(String 消息) {
		System.out.println();
		System.out.println("[错误] " + 消息);
	}

	public void 显示意外错误(RuntimeException 异常) {
		System.out.println();
		System.out.println("[系统异常] 本次操作已取消："
				+ 异常.getClass().getSimpleName() + " - " + 异常.getMessage());
		异常.printStackTrace(System.err);
	}

	public void 显示退出(String 消息) {
		System.out.println();
		System.out.println("[退出] " + 消息);
	}

	public void 显示赛季总结(宠物名录 名录, 游戏状态 状态) {
		int 总魅力 = 名录.全部().stream().mapToInt(宠物::get魅力值).sum();
		boolean 完整赛季 = 状态.赛季结束();
		boolean 通关 = 完整赛季 && 状态.是否通关();

		System.out.println();
		System.out.println("==================== 赛季总结 ====================");
		if (完整赛季) {
			System.out.println("赛季：10 天已结束");
		} else {
			System.out.println("赛季：第 " + 状态.get当前天数() + " 天提前退出");
		}
		System.out.println("最终资金：" + 状态.get资金());
		System.out.println("最终观众人气：" + 状态.get观众人气() + " / " + 游戏状态.通关人气);
		System.out.println("宠物总魅力：" + 总魅力);
		System.out.println("结果：" + (通关 ? "通关成功"
				: (完整赛季 ? "挑战失败" : "未完成赛季")));
		System.out.println("-------------------- 演出日志 --------------------");
		List<String> 日志 = 状态.get演出日志();
		if (日志.isEmpty()) {
			System.out.println("（本局没有演出记录）");
		} else {
			日志.forEach(System.out::println);
		}
		System.out.println("==================================================");
	}
}
