import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 宠物名录：负责编号分配、名称唯一校验和按编号查找。
 * 不再使用宠物类里的静态列表，便于后续存档和界面切换。
 */
public class 宠物名录 {
	private final Map<Integer, 宠物> 按编号 = new LinkedHashMap<>();
	private final Set<String> 已用名称 = new HashSet<>();
	private int 下一个编号 = 1;

	public void 注册(宠物 新宠物) {
		Objects.requireNonNull(新宠物, "宠物不能为空。");
		if (已用名称.contains(新宠物.get宠物名称())) {
			throw new 宠物名称重复异常(新宠物.get宠物名称());
		}
		新宠物.分配编号(下一个编号);
		下一个编号++;
		按编号.put(新宠物.get编号(), 新宠物);
		已用名称.add(新宠物.get宠物名称());
	}

	public 宠物 查找(int 编号) {
		宠物 目标 = 按编号.get(编号);
		if (目标 == null) {
			throw new 宠物编号越界异常(编号, 最小编号(), 最大编号());
		}
		return 目标;
	}

	public List<宠物> 全部() {
		return List.copyOf(按编号.values());
	}

	public List<宠物> 按编号排序() {
		return 全部();
	}

	public List<宠物> 按魅力值排序() {
		return 按编号.values().stream()
				.sorted(Comparator.comparingInt(宠物::get魅力值).reversed()
						.thenComparingInt(宠物::get编号))
				.toList();
	}

	public int 数量() {
		return 按编号.size();
	}

	public int 最小编号() {
		return 按编号.keySet().stream().mapToInt(Integer::intValue).min().orElse(1);
	}

	public int 最大编号() {
		return 按编号.keySet().stream().mapToInt(Integer::intValue).max().orElse(0);
	}
}
