import java.awt.GraphicsEnvironment;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Swing 图形界面独立入口。
 * 控制台入口仍是 Main，两者共用同一套领域模型、服务和存档。
 */
public class SwingMain {

	public static void main(String[] args) {
		if (args.length > 0 && "--cli".equals(args[0])) {
			Main.main(args);
			return;
		}
		boolean 经典模式 = args.length > 0 && "--classic".equals(args[0]);
		if (GraphicsEnvironment.isHeadless()) {
			System.out.println("当前是无头环境，Swing 界面不可用。请运行控制台入口 Main 或使用 --cli。");
			return;
		}

		SwingUtilities.invokeLater(() -> {
			try {
				UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
				UIManager.put("swing.boldMetal", Boolean.FALSE);
			} catch (Exception e) {
				System.err.println("无法启用跨平台外观，使用默认外观：" + e.getMessage());
			}

			if (经典模式) {
				宠物名录 名录 = 宠物岛数据.创建初始名录();
				游戏状态 状态 = new 游戏状态();
				Swing游戏界面 界面 = new Swing游戏界面(名录, 状态,
						new 表演服务(名录, 状态),
						new 经营服务(名录, 状态),
						new 存档服务());
				界面.setVisible(true);
			} else {
				星光导演界面 导演窗口 = new 星光导演界面();
				导演窗口.setVisible(true);
			}
		});
	}
}
