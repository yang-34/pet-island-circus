/**
 * 存档内容格式损坏、字段缺失或数值越界时抛出。
 */
public final class 存档损坏异常 extends 宠物岛异常 {
	private static final long serialVersionUID = 1L;

	public 存档损坏异常(String message) {
		super(message);
	}

	public 存档损坏异常(String message, Throwable cause) {
		super(message, cause);
	}
}
