/**
 * 注册宠物时发现名称重复抛出，保证原设计中“宠物名称唯一”的约束。
 */
public final class 宠物名称重复异常 extends 宠物岛异常 {
	private static final long serialVersionUID = 1L;

	private final String 宠物名称;

	public 宠物名称重复异常(String 宠物名称) {
		super("宠物名称「" + 宠物名称 + "」已存在，宠物名称必须唯一。");
		this.宠物名称 = 宠物名称;
	}

	public String get宠物名称() {
		return 宠物名称;
	}
}
