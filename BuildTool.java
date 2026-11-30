import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Stream;

import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

/**
 * 纯 JDK 构建脚本。
 * 用法：在 code/yj28 目录执行 java BuildTool.java
 * 产物：dist/PetIslandCircus-universal.jar（包含 classes 与 assets）
 */
public class BuildTool {
	private static final Path 源码目录 = Path.of("src", "Day16_Shiyan");
	private static final Path 资源目录 = Path.of("assets");
	private static final Path 构建目录 = Path.of("build");
	private static final Path 类目录 = 构建目录.resolve("classes");
	private static final Path 输出目录 = Path.of("dist");
	private static final Path JAR路径 = 输出目录.resolve("PetIslandCircus-universal.jar");

	public static void main(String[] args) throws Exception {
		if (!Files.isDirectory(源码目录)) {
			throw new IllegalStateException("找不到源码目录：" + 源码目录.toAbsolutePath());
		}
		if (!Files.isDirectory(资源目录)) {
			throw new IllegalStateException("找不到资源目录：" + 资源目录.toAbsolutePath());
		}

		删除目录(构建目录);
		Files.createDirectories(类目录);
		Files.createDirectories(输出目录);
		Files.deleteIfExists(JAR路径);

		List<Path> 源文件;
		try (Stream<Path> 流 = Files.list(源码目录)) {
			源文件 = 流.filter(路径 -> 路径.toString().endsWith(".java"))
					.sorted()
					.toList();
		}
		if (源文件.isEmpty()) {
			throw new IllegalStateException("源码目录中没有 .java 文件。");
		}

		JavaCompiler 编译器 = ToolProvider.getSystemJavaCompiler();
		if (编译器 == null) {
			throw new IllegalStateException("当前不是 JDK 环境，找不到系统 Java 编译器。");
		}
		DiagnosticCollector<JavaFileObject> 诊断 = new DiagnosticCollector<>();
		try (StandardJavaFileManager 文件管理器 = 编译器.getStandardFileManager(
				诊断, null, StandardCharsets.UTF_8)) {
			Iterable<? extends JavaFileObject> 编译单元 = 文件管理器.getJavaFileObjectsFromPaths(源文件);
			List<String> 选项 = List.of("--release", "17", "-encoding", "UTF-8",
					"-d", 类目录.toString());
			Boolean 成功 = 编译器.getTask(null, 文件管理器, 诊断, 选项, null, 编译单元).call();
			if (!Boolean.TRUE.equals(成功)) {
				诊断.getDiagnostics().forEach(诊断信息 -> System.err.println(诊断信息));
				throw new IllegalStateException("Java 编译失败。");
			}
		}

		Manifest 清单 = new Manifest();
		清单.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
		清单.getMainAttributes().put(Attributes.Name.MAIN_CLASS, "SwingMain");
		清单.getMainAttributes().put(Attributes.Name.IMPLEMENTATION_TITLE, "Pet Island Circus");
		清单.getMainAttributes().put(Attributes.Name.IMPLEMENTATION_VERSION, "2.0.0");

		try (OutputStream 输出 = Files.newOutputStream(JAR路径);
				JarOutputStream JAR = new JarOutputStream(输出, 清单)) {
			写入目录(JAR, 类目录, 类目录);
			写入目录(JAR, 资源目录, Path.of("."));
		}

		long 字节数 = Files.size(JAR路径);
		System.out.println("构建成功：" + JAR路径.toAbsolutePath());
		System.out.println("JAR 大小：" + String.format("%.1f KB", 字节数 / 1024.0));
	}

	private static void 写入目录(JarOutputStream JAR, Path 目录, Path 基准)
			throws IOException {
		List<Path> 待写入;
		try (Stream<Path> 流 = Files.walk(目录)) {
			待写入 = 流.filter(Files::isRegularFile)
					.sorted(Comparator.naturalOrder())
					.toList();
		}
		for (Path 文件 : 待写入) {
			String 条目名 = 基准.relativize(文件).toString().replace('\\', '/');
			if (条目名.isEmpty() || 条目名.equals("META-INF/MANIFEST.MF")) {
				continue;
			}
			JarEntry 条目 = new JarEntry(条目名);
			条目.setTime(Files.getLastModifiedTime(文件).toMillis());
			JAR.putNextEntry(条目);
			Files.copy(文件, JAR);
			JAR.closeEntry();
		}
	}

	private static void 删除目录(Path 目录) throws IOException {
		if (!Files.exists(目录)) {
			return;
		}
		try (Stream<Path> 流 = Files.walk(目录)) {
			流.sorted(Comparator.reverseOrder()).forEach(路径 -> {
				try {
					Files.deleteIfExists(路径);
				} catch (IOException e) {
					throw new UncheckedIOException(e);
				}
			});
		}
	}
}
