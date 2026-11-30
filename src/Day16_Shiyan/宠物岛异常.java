/**
 * 宠物岛业务异常基类。
 * 这类异常属于用户可以恢复的业务错误，统一由界面边界捕获并提示。
 */
public class 宠物岛异常 extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public 宠物岛异常(String message) {
		super(message);
	}

	public 宠物岛异常(String message, Throwable cause) {
		super(message, cause);
	}
}
