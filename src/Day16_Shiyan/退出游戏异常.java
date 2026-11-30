/**
 * 退出游戏信号。
 * 使用受检异常，确保它能穿过命令层并在主循环中被显式捕获。
 */
public class 退出游戏异常 extends Exception {
	private static final long serialVersionUID = 1L;

	public 退出游戏异常() {
		super("退出游戏。");
	}

	public 退出游戏异常(String message) {
		super(message);
	}

	public 退出游戏异常(String message, Throwable cause) {
		super(message, cause);
	}
}
