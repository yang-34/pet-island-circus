/**
 * 宠物没有实现马戏团专属接口，却被安排表演时抛出。
 */
public final class 宠物无表演能力异常 extends 宠物岛异常 {
	private static final long serialVersionUID = 1L;

	private final 宠物 目标宠物;

	public 宠物无表演能力异常(宠物 目标宠物) {
		super("宠物「" + 目标宠物.get宠物名称() + "」是" + 目标宠物.get宠物类型()
				+ "，没有实现马戏团专属接口，不能进行表演。");
		this.目标宠物 = 目标宠物;
	}

	public 宠物 get目标宠物() {
		return 目标宠物;
	}
}
