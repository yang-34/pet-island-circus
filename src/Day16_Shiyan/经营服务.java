import java.util.List;

/**
 * 经营服务：喂食、训练和结束一天的结算。
 */
public class 经营服务 {
	public static final int 喂食资金消耗 = 30;
	public static final int 喂食体力恢复 = 30;

	public static final int 训练行动点消耗 = 1;
	public static final int 训练资金消耗 = 20;
	public static final int 训练体力恢复 = 20;
	public static final int 训练魅力奖励 = 20;

	public static final int 每日基础资金 = 30;
	public static final int 每日基础人气 = 3;
	public static final int 每场演出资金 = 5;
	public static final int 每场演出人气 = 2;
	public static final int 每日体力恢复 = 100;

	private final 宠物名录 名录;
	private final 游戏状态 状态;

	public 经营服务(宠物名录 名录, 游戏状态 状态) {
		this.名录 = 名录;
		this.状态 = 状态;
	}

	/**
	 * 全体喂食：不消耗行动点，只消耗资金。
	 */
	public String 喂食() {
		状态.检查资金(喂食资金消耗);
		List<宠物> 全部宠物 = 名录.全部();
		boolean 有宠物需要恢复 = 全部宠物.stream().anyMatch(p -> p.get体力() < 100);
		if (!有宠物需要恢复) {
			throw new 宠物岛异常("所有宠物体力都已满，不需要喂食。");
		}

		状态.扣除资金(喂食资金消耗);
		全部宠物.forEach(p -> p.恢复体力(喂食体力恢复));
		String 消息 = "喂食成功：全体宠物恢复 " + 喂食体力恢复 + " 点体力，资金 -"
				+ 喂食资金消耗 + "。";
		状态.记录日志(消息);
		return 消息;
	}

	public String 训练(int 编号) {
		状态.检查行动点(训练行动点消耗);
		宠物 目标 = 名录.查找(编号);
		状态.检查资金(训练资金消耗);

		状态.扣除行动点(训练行动点消耗);
		状态.扣除资金(训练资金消耗);
		目标.恢复体力(训练体力恢复);
		目标.增加魅力值(训练魅力奖励);

		String 消息 = "训练成功：" + 目标.get宠物名称() + " 恢复 " + 训练体力恢复
				+ " 点体力，魅力 +" + 训练魅力奖励 + "，资金 -" + 训练资金消耗 + "。";
		状态.记录日志(消息);
		return 消息;
	}

	public String 结束一天() {
		int 旧天数 = 状态.get当前天数();
		int 当日表演次数 = 状态.get当日表演次数();
		int 资金收入 = 每日基础资金 + 当日表演次数 * 每场演出资金;
		int 人气收入 = 每日基础人气 + 当日表演次数 * 每场演出人气;

		状态.增加资金(资金收入);
		状态.增加观众人气(人气收入);
		名录.全部().forEach(p -> p.恢复体力(每日体力恢复));

		String 结算摘要 = "演出 " + 当日表演次数 + " 场，资金 +" + 资金收入 + "，人气 +"
				+ 人气收入 + "，全体宠物体力已恢复。";
		状态.记录日志("结束：" + 结算摘要);

		boolean 赛季结束 = 状态.进入下一天();
		String 消息 = "第 " + 旧天数 + " 天结束：" + 结算摘要;
		if (赛季结束) {
			return 消息 + " 10 天赛季结束。";
		}
		return 消息 + " 第 " + 状态.get当前天数() + " 天开始，行动点已重置。";
	}
}
