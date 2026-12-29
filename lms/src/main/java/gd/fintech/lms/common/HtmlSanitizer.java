package gd.fintech.lms.common;

import java.util.regex.Pattern;

import org.owasp.html.CssSchema;
import org.owasp.html.HtmlPolicyBuilder;
import org.owasp.html.PolicyFactory;

// 에디터(SmartEditor) 본문에서 허용한 태그와 서식만 남김
// 에디터를 사용하는 본문의 setter에서 호출하여 저장할 때와 조회할 때 모두 적용됨
public final class HtmlSanitizer {
	private static final Pattern NUMBER = Pattern.compile("[0-9]{1,4}%?");
	private static final Pattern COLOR = Pattern.compile("#[0-9a-fA-F]{3,6}|[a-zA-Z]{1,20}|rgb\\([0-9, ]{5,20}\\)");
	private static final Pattern ALIGN = Pattern.compile("(?i)left|right|center|justify|top|middle|bottom|baseline");
	private static final Pattern FONT_FACE = Pattern.compile("[\\p{L}\\p{N} ,'_-]{1,100}");
	// 에디터가 인용구와 표에 붙이는 이름
	private static final Pattern EDITOR_CLASS = Pattern.compile("se2_quote[0-9]{1,2}|__se_tbl(_ext)?");
	
	private static final PolicyFactory POLICY = new HtmlPolicyBuilder()
			.allowElements("p", "div", "br", "hr", "span", "font", "b", "strong", "i", "em", "u", "s", "strike", "del", "ins",
					"sub", "sup", "big", "small", "blockquote", "pre", "code", "center", "h1", "h2", "h3", "h4", "h5", "h6",
					"ul", "ol", "li", "dl", "dt", "dd",
					"table", "caption", "colgroup", "col", "thead", "tbody", "tfoot", "tr", "th", "td", "a", "img")
			// 속성이 없어도 태그 유지
			.allowWithoutAttributes("span", "font", "a")
			// 글꼴, 크기, 색, 정렬, 여백, 테두리 등 (주소를 불러오는 서식은 제외)
			.allowStyling(CssSchema.DEFAULT)
			.allowAttributes("align").matching(ALIGN).onElements("p", "div", "hr", "h1", "h2", "h3", "h4", "h5", "h6", "table", "tr", "th", "td", "img")
			.allowAttributes("valign").matching(ALIGN).onElements("tr", "th", "td")
			.allowAttributes("face").matching(FONT_FACE).onElements("font")
			.allowAttributes("size").matching(Pattern.compile("[+-]?[0-9]{1,2}")).onElements("font")
			.allowAttributes("color").matching(COLOR).onElements("font")
			.allowAttributes("bgcolor").matching(COLOR).onElements("table", "tr", "th", "td")
			.allowAttributes("width", "height").matching(NUMBER).onElements("table", "col", "tr", "th", "td", "img", "hr")
			.allowAttributes("border", "cellpadding", "cellspacing", "attr_no_border_tbl").matching(NUMBER).onElements("table")
			.allowAttributes("colspan", "rowspan", "span").matching(NUMBER).onElements("th", "td", "col", "colgroup")
			.allowAttributes("start").matching(NUMBER).onElements("ol")
			.allowAttributes("class").matching(EDITOR_CLASS).onElements("blockquote", "table")
			.allowAttributes("title").globally()
			// 링크와 이미지는 http, https, mailto와 사이트 안의 주소만 허용
			.allowStandardUrlProtocols()
			.allowAttributes("href").onElements("a")
			.allowAttributes("target").matching(true, "_blank", "_self").onElements("a")
			.requireRelsOnLinks("noopener", "noreferrer")
			.allowAttributes("src", "alt").onElements("img")
			.toFactory();
	
	private HtmlSanitizer() {
	}
	
	public static String clean(String html) {
		return html == null || html.isEmpty() ? html : POLICY.sanitize(html);
	}
}
