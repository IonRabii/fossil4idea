package org.github.irengrig.fossil4idea.local;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.vcs.VcsException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility for applying unified diff patches.
 */
public class DiffUtil {
    private static final Logger LOG = Logger.getInstance(DiffUtil.class);
    private static final Pattern HUNK_HEADER = Pattern.compile("^@@\\s*-(\\d+)(?:,(\\d+))?\\s*\\+(\\d+)(?:,(\\d+))?\\s*@@");

    public String execute(final String text, String patchContent, final String fileName) throws VcsException {
        patchContent = reversePatch(patchContent);
        return applyPatch(text, patchContent, fileName);
    }

    private String applyPatch(String text, String patchContent, String fileName) throws VcsException {
        List<String> lines = new ArrayList<>();
        for (String line : text.split("\n", -1)) {
            lines.add(line);
        }

        String[] patchLines = patchContent.split("\n");
        int patchIdx = 0;

        // Skip header lines until we find a hunk
        while (patchIdx < patchLines.length && !patchLines[patchIdx].startsWith("@@")) {
            patchIdx++;
        }

        while (patchIdx < patchLines.length) {
            String line = patchLines[patchIdx];
            Matcher matcher = HUNK_HEADER.matcher(line);
            if (!matcher.find()) {
                patchIdx++;
                continue;
            }

            int origStart = Integer.parseInt(matcher.group(1)) - 1; // 0-based
            patchIdx++;

            List<String> newLines = new ArrayList<>();
            int lineIdx = 0;

            // Copy lines before hunk
            while (lineIdx < origStart && lineIdx < lines.size()) {
                newLines.add(lines.get(lineIdx));
                lineIdx++;
            }

            // Process hunk
            while (patchIdx < patchLines.length && !patchLines[patchIdx].startsWith("@@")) {
                String patchLine = patchLines[patchIdx];
                if (patchLine.isEmpty()) {
                    newLines.add("");
                    lineIdx++;
                } else if (patchLine.startsWith(" ")) {
                    // Context line
                    newLines.add(patchLine.substring(1));
                    lineIdx++;
                } else if (patchLine.startsWith("+")) {
                    // Add line
                    newLines.add(patchLine.substring(1));
                } else if (patchLine.startsWith("-")) {
                    // Remove line - skip in source
                    lineIdx++;
                } else if (patchLine.startsWith("\\")) {
                    // "No newline at end of file" marker - skip
                } else {
                    // Context line without leading space
                    newLines.add(patchLine);
                    lineIdx++;
                }
                patchIdx++;
            }

            // Copy remaining lines after hunk
            while (lineIdx < lines.size()) {
                newLines.add(lines.get(lineIdx));
                lineIdx++;
            }

            lines = newLines;
        }

        return String.join("\n", lines);
    }

    public static String reversePatch(String patchContent) {
        final String[] strings = patchContent.split("\n");
        final StringBuilder sb = new StringBuilder();
        int cnt = 0;

        while (cnt < strings.length) {
            String s = strings[cnt];

            // Pass through context and header lines
            while (cnt < strings.length && contextOrHeader(s)) {
                sb.append(s);
                if (cnt < strings.length - 1) sb.append("\n");
                cnt++;
                if (cnt < strings.length) s = strings[cnt];
            }

            if (cnt >= strings.length) break;

            // Swap + and - lines
            final StringBuilder minus = new StringBuilder();
            final StringBuilder plus = new StringBuilder();
            s = strings[cnt];
            while (cnt < strings.length && (s.startsWith("+") || s.startsWith("-"))) {
                if (s.startsWith("+")) {
                    minus.append("-").append(s.substring(1)).append("\n");
                } else {
                    plus.append("+").append(s.substring(1)).append("\n");
                }
                cnt++;
                if (cnt < strings.length) s = strings[cnt];
            }
            sb.append(minus);
            sb.append(plus);
        }

        String val = sb.toString();
        if (val.endsWith("\n")) {
            return val.substring(0, val.length() - 1);
        }
        return val;
    }

    private static boolean contextOrHeader(String s) {
        if (s.startsWith("+++")) return true;
        if (s.startsWith("---")) return true;
        if (s.startsWith("@@")) return true;
        return !s.startsWith("+") && !s.startsWith("-");
    }
}
