/**
 * 宠物编号不存在或超出当前有效范围时抛出。
 */
public final class 宠物编号越界异常 extends 宠物岛异常 {
	private static final long serialVersionUID = 1L;

	private final int 输入编号;
	private final int 最小编号;
	private final int 最大编号;

	public 宠物编号越界异常(int 输入编号, int 最小编号, int 最大编号) {
		super(最大编号 >= 最小编号
				? "宠物编号 " + 输入编号 + " 不存在，当前有效范围是 " + 最小编号 + "-" + 最大编号 + "。"
				: "宠物编号 " + 输入编号 + " 不存在，当前还没有注册任何宠物。");
		this.输入编号 = 输入编号;
		this.最小编号 = 最小编号;
		this.最大编号 = 最大编号;
	}

	public int get输入编号() {
		return 输入编号;
	}

	public int get最小编号() {
		return 最小编号;
	}

	public int get最大编号() {
		return 最大编号;
	}
}
