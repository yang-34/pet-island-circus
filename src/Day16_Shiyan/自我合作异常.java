/**
 * 合作表演的双方编号相同时抛出。
 */
public final class 自我合作异常 extends 宠物岛异常 {
	private static final long serialVersionUID = 1L;

	private final 宠物 目标宠物;

	public 自我合作异常(宠物 目标宠物) {
		super("宠物「" + 目标宠物.get宠物名称() + "」不能自己和自己合作表演，请选择两个不同的编号。");
		this.目标宠物 = 目标宠物;
	}

	public 宠物 get目标宠物() {
		return 目标宠物;
	}
}
