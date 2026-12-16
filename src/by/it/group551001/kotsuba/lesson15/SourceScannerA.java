package by.it.group551001.kotsuba.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {
    static class FileRecord implements Comparable<FileRecord> {
        final int size;
        final String path;
        FileRecord(int size, String path) {
            this.size = size;
            this.path = path;
        }
        @Override
        public int compareTo(FileRecord other) {
            if (this.size != other.size) return Integer.compare(this.size, other.size);
            return this.path.compareTo(other.path);
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;

        Path root = Path.of(src);
        List<Path> javaFiles;
        try (Stream<Path> stream = Files.walk(root)) {
            javaFiles = stream.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".java")).toList();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        List<FileRecord> records = new ArrayList<>();

        for (Path path : javaFiles) {
            try {
                String content = Files.readString(path);
                if (content.contains("@Test") || content.contains("org.junit.Test")) continue;

                StringBuilder sb = new StringBuilder(content.length());
                String[] lines = content.split("\r?\n");
                for(String line : lines){
                    String trimed = line.trim();
                    if(trimed.startsWith("package ") || trimed.startsWith("import ")) continue;
                    sb.append(line).append("\n");
                }
                String text = sb.toString();

                int start = 0;
                while(start<text.length() && text.charAt(start)<33) start++;
                int end = text.length();
                while(end>start && text.charAt(end-1)<33) end--;

                text = text.substring(start,end);
                int size = text.getBytes(StandardCharsets.UTF_8).length;
                String relPath = root.relativize(path).toString();
                records.add(new FileRecord(size, relPath));

            } catch (Exception e) {
                continue;
            }
        }
        Collections.sort(records);
        for (FileRecord record : records) {
            System.out.println(record.size + " " + record.path);
        }
    }
}
