/**
 * 资金不足以完成当前操作时抛出。
 */
public final class 资金不足异常 extends 宠物岛异常 {
	private static final long serialVersionUID = 1L;

	private final int 需要资金;
	private final int 当前资金;

	public 资金不足异常(int 需要资金, int 当前资金) {
		super("资金不足：本次需要 " + 需要资金 + "，当前只有 " + 当前资金 + "。");
		this.需要资金 = 需要资金;
		this.当前资金 = 当前资金;
	}

	public int get需要资金() {
		return 需要资金;
	}

	public int get当前资金() {
		return 当前资金;
	}
}
