package derpibooru.derpy.server.parsers;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

/**
 * Converts the Markdown used by Derpibooru for descriptions and comments into
 * the small HTML subset understood by {@code HtmlTextView}.
 */
public final class MarkdownToHtml {
    private static final Parser PARSER = Parser.builder().build();
    private static final HtmlRenderer RENDERER = HtmlRenderer.builder()
            .escapeHtml(true)
            .build();

    private MarkdownToHtml() { }

    public static String convert(String markdown) {
        if (markdown == null || markdown.trim().isEmpty()) {
            return "";
        }
        Node document = PARSER.parse(markdown);
        return RENDERER.render(document);
    }
}
