package gd.fintech.lms.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;

class HtmlSanitizerTest {
	
	@ParameterizedTest
	@ValueSource(strings = {
			"<p style=\"text-align:center\">가운데</p>",
			"<span style=\"font-size:14pt\">크기</span>",
			"<span style=\"color:rgb( 255 , 0 , 0 )\">색</span>",
			"<b>굵게</b><i>기울임</i><u>밑줄</u><strike>취소선</strike>",
			"<blockquote class=\"se2_quote1\">인용</blockquote>",
			"<img src=\"https://example.com/a.png\" width=\"100\" />",
			"<img src=\"/lms/resource/questionFile/a.png\" />",
			"<ul><li>목록</li></ul>",
			"<table border=\"1\" cellpadding=\"0\" cellspacing=\"0\" class=\"__se_tbl\"><tbody><tr><td width=\"245\">표</td></tr></tbody></table>" })
	void 에디터_서식은_유지(String html) {
		assertThat(HtmlSanitizer.clean(html)).isEqualTo(html);
	}
	
	@Test
	void 글꼴과_배경색_유지() {
		String html = HtmlSanitizer.clean("<span style=\"font-family: 나눔고딕, NanumGothic; background-color: rgb(255, 239, 0);\">글꼴</span>"
				+ "<table style=\"border:1px dashed #c7c7c7; border-left:0;\"><tbody><tr><td>표</td></tr></tbody></table>"
				+ "<font face=\"돋움\" color=\"#ff0000\">글꼴</font>");
		assertThat(html).contains("나눔고딕").containsIgnoringCase("nanumgothic").contains("background-color").contains("dashed").contains("border-left").contains("face=\"돋움\"").contains("ff0000");
	}
	
	@Test
	void 링크는_새창_설정과_함께_유지() {
		assertThat(HtmlSanitizer.clean("<a href=\"https://example.com/?a=1&amp;b=2\" target=\"_blank\">링크</a>"))
				.contains("href=\"https://example.com/?a").contains("target=\"_blank\"").contains("noopener");
	}
	
	@ParameterizedTest
	@ValueSource(strings = {
			"<script>alert(1)</script>",
			"<img src=\"x\" onerror=\"alert(1)\">",
			"<a href=\"javascript:alert(1)\">a</a>",
			"<a href=\"java&#10;script:alert(1)\">a</a>",
			"<svg onload=\"alert(1)\"></svg>",
			"<iframe src=\"https://example.com\"></iframe>",
			"<form action=\"/\"><input name=\"a\"></form>",
			"<style>body{display:none}</style>",
			"<p style=\"background:url(https://example.com/a)\">a</p>",
			"<p onclick=\"alert(1)\">a</p>",
			"</textarea><script>alert(1)</script>" })
	void 실행되는_내용은_제거(String html) {
		assertThat(HtmlSanitizer.clean(html).toLowerCase())
				.doesNotContain("<script", "alert(1)\"", "javascript", "script:", "onerror", "onload", "onclick", "<svg", "<iframe", "<form", "<input", "<style", "url(", "</textarea");
	}
	
	// 저장과 조회에서 두 번 적용해도 내용이 달라지지 않음
	@ParameterizedTest
	@ValueSource(strings = {
			"a &lt;script&gt; &amp; b = 1 + 2 @ `c` {{d}}",
			"&amp;lt;b&amp;gt; &nbsp; \"따옴표\" '작은따옴표'",
			"if (a < b && c > d)",
			"<p style=\"font-family:'맑은 고딕'\">글<br>자</p><a href=\"https://example.com/?a=1&b=2\">링크</a>" })
	void 여러번_적용해도_같은_결과(String html) {
		String once = HtmlSanitizer.clean(html);
		assertThat(HtmlSanitizer.clean(once)).isEqualTo(once);
	}
	
	@Test
	void 빈_값은_그대로() {
		assertThat(HtmlSanitizer.clean(null)).isNull();
		assertThat(HtmlSanitizer.clean("")).isEmpty();
	}
}
