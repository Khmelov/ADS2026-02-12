package by.bsuir.dsa.csv2026.gr551001.Евтушенко;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Solution {

    static class InvertedIndex {
        private static final int K = 128;

        private static class Vert {
            int[] next = new int[K];
            BitSet pageIds = null;

            Vert() {
                Arrays.fill(next, -1);
            }
        }

        private final List<Vert> trie = new ArrayList<>();
        private final List<String> pages = new ArrayList<>();
        private final Set<String> seenPages = new HashSet<>();

        public InvertedIndex() {
            trie.add(new Vert());
        }

        public void addPage(String page) {
            if (!seenPages.add(page)) {
                return;
            }
            int pageId = pages.size();
            pages.add(page);

            int start = 0;
            int len = page.length();
            for (int i = 0; i <= len; i++) {
                if (i == len || page.charAt(i) == ' ') {
                    if (i > start) {
                        insertWord(page, start, i, pageId);
                    }
                    start = i + 1;
                }
            }
        }

        private void insertWord(String text, int start, int end, int pageId) {
            int v = 0;
            for (int i = start; i < end; i++) {
                int c = text.charAt(i);
                if (trie.get(v).next[c] == -1) {
                    trie.get(v).next[c] = trie.size();
                    trie.add(new Vert());
                }
                v = trie.get(v).next[c];
            }
            Vert node = trie.get(v);
            if (node.pageIds == null) {
                node.pageIds = new BitSet();
            }
            node.pageIds.set(pageId);
        }

        private BitSet getWordPages(String text, int start, int end) {
            int v = 0;
            for (int i = start; i < end; i++) {
                int c = text.charAt(i);
                if (trie.get(v).next[c] == -1) {
                    return null;
                }
                v = trie.get(v).next[c];
            }
            return trie.get(v).pageIds;
        }

        public List<String> query(String queryStr) {
            List<String> result = new ArrayList<>();
            BitSet intersection = null;
            int start = 0;
            int len = queryStr.length();

            for (int i = 0; i <= len; i++) {
                if (i == len || queryStr.charAt(i) == ' ') {
                    if (i > start) {
                        BitSet wordPages = getWordPages(queryStr, start, i);
                        if (wordPages == null) {
                            return result;
                        }
                        if (intersection == null) {
                            intersection = (BitSet) wordPages.clone();
                        } else {
                            intersection.and(wordPages);
                        }
                        if (intersection.isEmpty()) {
                            return result;
                        }
                    }
                    start = i + 1;
                }
            }

            if (intersection != null) {
                for (int id = intersection.nextSetBit(0); id >= 0; id = intersection.nextSetBit(id + 1)) {
                    result.add(pages.get(id));
                }
            }

            return result;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);

        InvertedIndex index = new InvertedIndex();
        String command;
        boolean firstQuery = true;

        while ((command = br.readLine()) != null) {
            command = command.trim();
            if (command.equals("page")) {
                String pageContent = br.readLine();
                if (pageContent != null) {
                    index.addPage(pageContent);
                }
            } else if (command.equals("query")) {
                String queryContent = br.readLine();
                if (queryContent != null) {
                    if (!firstQuery) {
                        out.println();
                    }
                    firstQuery = false;

                    List<String> matches = index.query(queryContent);
                    for (String match : matches) {
                        out.println(match);
                    }
                }
            }
        }

        out.flush();
    }
}