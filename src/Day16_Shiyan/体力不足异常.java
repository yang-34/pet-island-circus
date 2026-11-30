/**
 * 宠物体力不足以完成当前操作时抛出。
 */
public final class 体力不足异常 extends 宠物岛异常 {
	private static final long serialVersionUID = 1L;

	private final 宠物 目标宠物;
	private final int 需要体力;
	private final int 当前体力;

	public 体力不足异常(宠物 目标宠物, int 需要体力, int 当前体力) {
		super("宠物「" + 目标宠物.get宠物名称() + "」体力不足：需要 " + 需要体力
				+ " 点，当前只有 " + 当前体力 + " 点。");
		this.目标宠物 = 目标宠物;
		this.需要体力 = 需要体力;
		this.当前体力 = 当前体力;
	}

	public 宠物 get目标宠物() {
		return 目标宠物;
	}

	public int get需要体力() {
		return 需要体力;
	}

	public int get当前体力() {
		return 当前体力;
	}
}
