/**
 * 当天剩余行动点不足以完成当前操作时抛出。
 */
public final class 行动点不足异常 extends 宠物岛异常 {
	private static final long serialVersionUID = 1L;

	private final int 需要行动点;
	private final int 当前行动点;

	public 行动点不足异常(int 需要行动点, int 当前行动点) {
		super("行动点不足：本次需要 " + 需要行动点 + " 点，当前只有 " + 当前行动点 + " 点。");
		this.需要行动点 = 需要行动点;
		this.当前行动点 = 当前行动点;
	}

	public int get需要行动点() {
		return 需要行动点;
	}

	public int get当前行动点() {
		return 当前行动点;
	}
}
