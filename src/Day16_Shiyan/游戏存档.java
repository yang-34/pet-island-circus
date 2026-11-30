import java.util.List;

/**
 * 读档时先解析出的完整快照，校验通过后才会应用到游戏状态。
 */
public record 游戏存档(int 天数, int 行动点, int 资金, int 观众人气,
		int 当日表演次数, List<宠物快照> 宠物列表) {

	public record 宠物快照(int 编号, int 魅力值, int 体力) {
	}

	public 游戏存档 {
		宠物列表 = List.copyOf(宠物列表);
	}
}
