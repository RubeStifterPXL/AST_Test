package be.pxl.qacademy.mobile.support;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Compacte tekstversie van de page source (één regel per element met id, tekst of beschrijving),
 * voor in het CI-log. Handig als de artifacts niet bereikbaar zijn; aan te zetten met DUMP_UI=true.
 */
final class UiDump {

    private static final Pattern NODE = Pattern.compile("<([\\w.]+)((?:\\s+[\\w:-]+=\"[^\"]*\")*)\\s*/?>");
    private static final Pattern ATTR = Pattern.compile("([\\w:-]+)=\"([^\"]*)\"");

    private UiDump() {
    }

    static String compact(String name, String source) {
        StringBuilder out = new StringBuilder("===== UI-DUMP " + name + " =====\n");
        Matcher node = NODE.matcher(source);
        while (node.find()) {
            String id = "", text = "", desc = "", bounds = "", cls = node.group(1), flags = "";
            Matcher a = ATTR.matcher(node.group(2));
            while (a.find()) {
                switch (a.group(1)) {
                    case "resource-id" -> id = a.group(2);
                    case "text" -> text = a.group(2);
                    case "content-desc" -> desc = a.group(2);
                    case "bounds" -> bounds = a.group(2);
                    case "checked", "selected", "scrollable", "checkable" -> {
                        if ("true".equals(a.group(2))) {
                            flags += a.group(1).charAt(0) == 's' ? a.group(1).substring(0, 3) + " " : a.group(1) + " ";
                        }
                    }
                    default -> { }
                }
            }
            if (!id.isEmpty() || !text.isEmpty() || !desc.isEmpty() || !flags.isEmpty()) {
                out.append(cls.substring(cls.lastIndexOf('.') + 1)).append(" id=").append(id)
                        .append(" t=\"").append(text).append("\" d=\"").append(desc).append("\" ")
                        .append(bounds).append(' ').append(flags.trim()).append('\n');
            }
        }
        return out.append("===== EINDE UI-DUMP =====").toString();
    }
}
