package by.it.group551003.sologub.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerA {

    private static class FileInfo {
        long size;
        String path;

        FileInfo(long size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {
        String srcPath = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        File srcDir = new File(srcPath);

        if (!srcDir.exists() || !srcDir.isDirectory()) {
            return;
        }

        List<FileInfo> results = new ArrayList<>();
        walk(srcDir, srcDir, results);

        results.sort(new Comparator<FileInfo>() {
            @Override
            public int compare(FileInfo o1, FileInfo o2) {
                int sizeCompare = Long.compare(o1.size, o2.size);
                if (sizeCompare != 0) {
                    return sizeCompare;
                }
                return o1.path.compareTo(o2.path);
            }
        });

        for (FileInfo info : results) {
            System.out.println(info.size + " " + info.path);
        }
    }

    private static void walk(File dir, File rootDir, List<FileInfo> results) {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                walk(file, rootDir, results);
            } else if (file.getName().endsWith(".java")) {
                processFile(file, rootDir, results);
            }
        }
    }

    private static void processFile(File file, File rootDir, List<FileInfo> results) {

        try (java.io.BufferedReader reader = java.nio.file.Files.newBufferedReader(
                file.toPath(), java.nio.charset.StandardCharsets.UTF_8)) {

            StringBuilder content = new StringBuilder();
            String line;
            boolean isTest = false;

            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                    continue;
                }
                if (trimmed.contains("@Test") || trimmed.contains("org.junit.Test")) {
                    isTest = true;
                    break;
                }
                content.append(line).append("\n");
            }

            if (isTest) {
                return;
            }

            String cleanedText = content.toString().trim();
            byte[] bytes = cleanedText.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            String relativePath = rootDir.toPath().relativize(file.toPath()).toString();

            results.add(new FileInfo(bytes.length, relativePath));

        } catch (java.nio.charset.MalformedInputException e) {

        } catch (java.io.IOException e) {

        }
    }
}