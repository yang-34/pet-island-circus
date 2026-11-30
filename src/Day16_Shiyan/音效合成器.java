import java.awt.GraphicsEnvironment;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * 纯 JDK 程序化马林巴/星光钟琴音效合成器（无外部音频依赖，异步不阻塞 Swing EDT）。
 * 在无头环境或无音频设备上自动静默降级。
 */
public final class 音效合成器 {

	private static final float 采样率 = 22050f;
	private static final double[] 五声音阶 = {
			523.25, 587.33, 659.25, 783.99, 880.00,
			1046.50, 1174.66, 1318.51, 1567.98
	};

	private static final ExecutorService 音频线程 = Executors.newSingleThreadExecutor(r -> {
		Thread t = new Thread(r, "pet-island-audio");
		t.setDaemon(true);
		return t;
	});

	private static volatile boolean 静音 = false;

	private 音效合成器() {
	}

	public static boolean is静音() {
		return 静音;
	}

	public static void set静音(boolean 是否静音) {
		静音 = 是否静音;
	}

	public static void 播放点击() {
		播放音列(new double[] { 660.0 }, new int[] { 45 }, 0.18, true);
	}

	public static void 播放连击音(int 连击序号) {
		int idx = Math.max(0, Math.min(五声音阶.length - 1, 连击序号));
		double f = 五声音阶[idx];
		播放音列(new double[] { f, f * 1.5 }, new int[] { 85, 70 }, 0.22, false);
	}

	public static void 播放暴击音(boolean 完美) {
		if (完美) {
			播放音列(new double[] { 659.25, 783.99, 1046.50, 1318.51 },
					new int[] { 65, 65, 80, 180 }, 0.26, false);
		} else {
			播放音列(new double[] { 587.33, 880.00 }, new int[] { 70, 120 }, 0.22, false);
		}
	}

	public static void 播放过关音() {
		播放音列(new double[] { 523.25, 659.25, 783.99, 1046.50 },
				new int[] { 75, 75, 85, 220 }, 0.26, false);
	}

	public static void 播放购买音() {
		播放音列(new double[] { 987.77, 1318.51 }, new int[] { 55, 115 }, 0.22, false);
	}

	public static void 播放错误音() {
		播放音列(new double[] { 220.0, 174.61 }, new int[] { 80, 130 }, 0.22, true);
	}

	private static void 播放音列(double[] 频率, int[] 时长毫秒, double 音量, boolean 偏柔和) {
		if (静音 || GraphicsEnvironment.isHeadless()) {
			return;
		}
		音频线程.submit(() -> {
			try {
				AudioFormat 格式 = new AudioFormat(采样率, 16, 1, true, false);
				try (SourceDataLine line = AudioSystem.getSourceDataLine(格式)) {
					line.open(格式, 4096);
					line.start();
					for (int i = 0; i < 频率.length; i++) {
						byte[] pcm = 合成单音(频率[i], 时长毫秒[i], 音量, 偏柔和);
						line.write(pcm, 0, pcm.length);
					}
					line.drain();
				}
			} catch (Throwable ignored) {
			}
		});
	}

	private static byte[] 合成单音(double hz, int ms, double vol, boolean soft) {
		int n = Math.max(1, (int) (采样率 * ms / 1000.0));
		byte[] buf = new byte[n * 2];
		int attack = Math.max(1, (int) (n * 0.08));
		for (int i = 0; i < n; i++) {
			double t = i / 采样率;
			double env = i < attack
					? (double) i / attack
					: Math.exp(-4.2 * (i - attack) / Math.max(1, n - attack));
			double wave = Math.sin(2.0 * Math.PI * hz * t) * 0.78
					+ Math.sin(2.0 * Math.PI * hz * 2.0 * t) * (soft ? 0.08 : 0.22);
			short sample = (short) Math.max(-32767, Math.min(32767, wave * env * vol * 32767));
			buf[i * 2] = (byte) (sample & 0xFF);
			buf[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
		}
		return buf;
	}
}
