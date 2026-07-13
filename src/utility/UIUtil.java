package utility;

public final class UIUtil {
    private UIUtil() {}

    public static String repeat(char c, int n) {
        if (n <= 0) return "";
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }

    // Returns a '-' line whose length equals the longest provided line (or a min width)
    public static String separatorFor(String... lines) {
        int max = 0;
        if (lines != null) {
            for (String s : lines) if (s != null && s.length() > max) max = s.length();
        }
        if (max < 10) max = 10;
        return repeat('-', max);
    }
}