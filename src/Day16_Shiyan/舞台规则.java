import java.util.List;

/**
 * 8 晚星光巡演 KPI 关卡与每晚随机评委/场地规则。
 */
public final class 舞台规则 {

	public record 夜晚关卡(
			int 夜数,
			String 标题,
			int 目标KPI,
			boolean 是Boss夜,
			String 规则名称,
			String 规则说明,
			boolean 防腻惩罚,
			boolean 压轴门槛,
			boolean 暴雨减益,
			boolean 鸟语加成,
			boolean 终极盛典,
			boolean 混搭偏爱) {
	}

	private record 场馆风向(String 名称, String 说明, boolean 暴雨, boolean 鸟语, boolean 混搭) {
	}

	private static final List<场馆风向> 随机风向池 = List.of(
			new 场馆风向("星光鸟语夜", "鸟类/企鹅演员上场时，每只额外 +0.35 倍率", false, true, false),
			new 场馆风向("暴雨湿滑台", "舞台全员额外消耗 8 点体力，但基础分 +90", true, false, false),
			new 场馆风向("混搭狂欢夜", "3 幕均不同动物大类或不同物种时，总倍率额外 +0.4", false, false, true),
			new 场馆风向("黄金返场夜", "观众情绪高涨：本晚所有正统羁绊额外 +0.25 倍率", false, false, false)
	);

	private 舞台规则() {
	}

	public static 夜晚关卡 构建关卡(int 夜数, int 随机索引) {
		场馆风向 风向 = 随机风向池.get(Math.floorMod(随机索引, 随机风向池.size()));
		return switch (夜数) {
			case 1 -> new 夜晚关卡(1, "第 1 晚 · 海岛热身首演", 420, false,
					风向.名称(), 风向.说明(), false, false, 风向.暴雨(), 风向.鸟语(), false, 风向.混搭());
			case 2 -> new 夜晚关卡(2, "第 2 晚 · 码头人气升温", 780, false,
					风向.名称(), 风向.说明(), false, false, 风向.暴雨(), 风向.鸟语(), false, 风向.混搭());
			case 3 -> new 夜晚关卡(3, "第 3 晚 [BOSS] · 严苛防腻大考", 1350, true,
					"BOSS·严苛防腻", "上一场刚刚登台的演员本场基础分 -40%（后台带苍华可完全免疫！）",
					true, false, false, false, false, false);
			case 4 -> new 夜晚关卡(4, "第 4 晚 · 黄金假日档期", 2100, false,
					风向.名称(), 风向.说明(), false, false, 风向.暴雨(), 风向.鸟语(), false, 风向.混搭());
			case 5 -> new 夜晚关卡(5, "第 5 晚 · 全岛聚光焦点", 3200, false,
					风向.名称(), 风向.说明(), false, false, 风向.暴雨(), 风向.鸟语(), false, 风向.混搭());
			case 6 -> new 夜晚关卡(6, "第 6 晚 [BOSS] · 高潮压轴评审", 4800, true,
					"BOSS·压轴大考", "第 3 幕(压轴)演员贡献基础分须 ≥280，否则总倍率 ×0.65！",
					false, true, false, false, false, false);
			case 7 -> new 夜晚关卡(7, "第 7 晚 · 巅峰巡演前夜", 6800, false,
					风向.名称(), 风向.说明(), false, false, 风向.暴雨(), 风向.鸟语(), false, 风向.混搭());
			default -> new 夜晚关卡(8, "第 8 晚 [FINAL BOSS] · 终极星光盛典", 9800, true,
					"终极盛典", "全员体力消耗 +10（苍华可免），所有激活羁绊额外 +0.4 倍率！",
					false, false, false, false, true, false);
		};
	}
}
