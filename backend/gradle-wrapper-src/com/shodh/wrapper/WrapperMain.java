package com.shodh.wrapper;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Locale;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Minimal Gradle wrapper implementation used when the official Gradle wrapper JAR
 * is not available. It downloads the configured Gradle distribution (if missing),
 * extracts it under `.gradle-wrapper/dist`, and delegates execution to the
 * corresponding `gradle` launcher script.
 */
public final class WrapperMain {

    private static final String PROPERTIES_PATH = "gradle/wrapper/gradle-wrapper.properties";
    private static final String FALLBACK_DISTRIBUTION =
            "https://services.gradle.org/distributions/gradle-8.7-bin.zip";

    private WrapperMain() {
        // Utility class.
    }

    public static void main(String[] args) throws Exception {
        Path projectDir = Path.of("").toAbsolutePath();

        Properties properties = loadProperties(projectDir.resolve(PROPERTIES_PATH));
        String distributionUrl = properties.getProperty("distributionUrl", FALLBACK_DISTRIBUTION);

        WrapperPaths paths = computePaths(projectDir, distributionUrl);

        if (!Files.exists(paths.distributionBaseDir())) {
            downloadIfNecessary(distributionUrl, paths.distributionZip());
            extractDistribution(paths.distributionZip(), paths.distributionBaseDir());
        }

        Path gradleExecutable = locateGradleExecutable(paths.distributionBaseDir());

        int exitCode = invokeGradle(projectDir, gradleExecutable, args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    private static Properties loadProperties(Path propertiesFile) throws IOException {
        Properties props = new Properties();
        if (Files.exists(propertiesFile)) {
            try (InputStream in = Files.newInputStream(propertiesFile)) {
                props.load(in);
            }
        }
        return props;
    }

    private static WrapperPaths computePaths(Path projectDir, String distributionUrl) {
        String fileName = distributionUrl.substring(distributionUrl.lastIndexOf('/') + 1);
        String baseName = fileName.endsWith(".zip") ? fileName.substring(0, fileName.length() - 4) : fileName;

        Path cacheDir = projectDir.resolve(".gradle-wrapper");
        Path downloadsDir = cacheDir.resolve("downloads");
        Path distRoot = cacheDir.resolve("dist").resolve(baseName);
        Path zipPath = downloadsDir.resolve(fileName);
        return new WrapperPaths(projectDir, zipPath, distRoot);
    }

    private static void downloadIfNecessary(String url, Path destination) throws IOException {
        if (Files.exists(destination)) {
            return;
        }
        Files.createDirectories(destination.getParent());

        System.out.println("[wrapper] Downloading Gradle distribution from " + url);
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setConnectTimeout((int) Duration.ofSeconds(30).toMillis());
        connection.setReadTimeout((int) Duration.ofMinutes(2).toMillis());

        int status = connection.getResponseCode();
        if (status >= 400) {
            throw new IOException("Failed to download distribution: HTTP " + status);
        }

        try (InputStream in = new BufferedInputStream(connection.getInputStream());
             OutputStream out = Files.newOutputStream(destination)) {
            in.transferTo(out);
        }
    }

    private static void extractDistribution(Path zipFile, Path distRoot) throws IOException {
        Files.createDirectories(distRoot);
        System.out.println("[wrapper] Extracting " + zipFile.getFileName());
        try (InputStream in = Files.newInputStream(zipFile);
             ZipInputStream zipIn = new ZipInputStream(in)) {
            ZipEntry entry;
            while ((entry = zipIn.getNextEntry()) != null) {
                Path target = distRoot.resolve(entry.getName());
                if (entry.isDirectory()) {
                    Files.createDirectories(target);
                } else {
                    Files.createDirectories(target.getParent());
                    Files.copy(zipIn, target, StandardCopyOption.REPLACE_EXISTING);
                    if (!isWindows() && entry.getName().endsWith("/bin/gradle")) {
                        setExecutable(target);
                    }
                }
                zipIn.closeEntry();
            }
        }
    }

    private static Path locateGradleExecutable(Path distributionBaseDir) throws IOException {
        if (!Files.exists(distributionBaseDir)) {
            throw new IOException("Gradle distribution directory missing: " + distributionBaseDir);
        }
        try (var stream = Files.walk(distributionBaseDir, 2)) {
            return stream.filter(Files::isDirectory)
                    .filter(path -> !path.equals(distributionBaseDir))
                    .filter(path -> path.getFileName().toString().startsWith("gradle-"))
                    .map(WrapperMain::resolveExecutable)
                    .filter(Files::exists)
                    .findFirst()
                    .orElseThrow(() -> new IOException("Gradle executable was not found under " + distributionBaseDir));
        }
    }

    private static Path resolveExecutable(Path distributionDir) {
        boolean isWindows = isWindows();
        return distributionDir.resolve("bin").resolve(isWindows ? "gradle.bat" : "gradle");
    }

    private static void setExecutable(Path file) throws IOException {
        if (FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) {
            var perms = Files.getPosixFilePermissions(file);
            perms.add(java.nio.file.attribute.PosixFilePermission.OWNER_EXECUTE);
            perms.add(java.nio.file.attribute.PosixFilePermission.GROUP_EXECUTE);
            perms.add(java.nio.file.attribute.PosixFilePermission.OTHERS_EXECUTE);
            Files.setPosixFilePermissions(file, perms);
        } else {
            file.toFile().setExecutable(true, false);
        }
    }

    private static int invokeGradle(Path projectDir, Path gradleExecutable, String[] args)
            throws IOException, InterruptedException {
        if (!Files.exists(gradleExecutable)) {
            throw new IOException("Gradle executable not found at " + gradleExecutable);
        }

        String[] command = new String[args.length + 1];
        command[0] = gradleExecutable.toString();
        System.arraycopy(args, 0, command, 1, args.length);

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(projectDir.toFile());
        processBuilder.inheritIO();

        Process process = processBuilder.start();
        return process.waitFor();
    }

    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase(Locale.ENGLISH).contains("win");
    }

    private record WrapperPaths(
            Path projectDir,
            Path distributionZip,
            Path distributionBaseDir) {
    }
}
