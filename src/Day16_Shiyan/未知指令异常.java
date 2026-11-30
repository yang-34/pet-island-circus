/**
 * 菜单字母序号不存在时抛出。
 */
public final class 未知指令异常 extends 宠物岛异常 {
	private static final long serialVersionUID = 1L;

	private final String 指令;

	public 未知指令异常(String 指令) {
		super("未知指令「" + 指令 + "」，请输入菜单中列出的字母序号。");
		this.指令 = 指令;
	}

	public String get指令() {
		return 指令;
	}
}
