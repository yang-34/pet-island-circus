/**
 * 一次表演的纯数据结果。
 * 动物只负责描述表演和给出基础魅力增量，实际结算由表演服务完成。
 */
public record 表演结果(String 描述, int 发起者魅力增量, int 合作者魅力增量) {

	public 表演结果 {
		if (描述 == null || 描述.isBlank()) {
			throw new IllegalArgumentException("表演描述不能为空。");
		}
		if (发起者魅力增量 < 0 || 合作者魅力增量 < 0) {
			throw new IllegalArgumentException("魅力增量不能为负数。");
		}
	}

	public static 表演结果 单人(String 描述, int 魅力增量) {
		return new 表演结果(描述, 魅力增量, 0);
	}

	public static 表演结果 双人(String 描述, int 发起者魅力增量, int 合作者魅力增量) {
		return new 表演结果(描述, 发起者魅力增量, 合作者魅力增量);
	}
}
