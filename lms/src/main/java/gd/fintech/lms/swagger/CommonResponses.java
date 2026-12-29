package gd.fintech.lms.swagger;

import org.springdoc.core.customizers.OpenApiCustomizer;

import gd.fintech.lms.swagger.ResponseSchema.ErrorItem;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;

// 필터와 인터셉터가 처리하는 인증 방식과 공통 오류를 주소에 맞게 추가
// (LoginXxxFilter, CsrfFilter, AccessInterceptor의 동작이 바뀌면 함께 수정)
class CommonResponses implements OpenApiCustomizer {
	private static final String JSON = "application/json";
	private static final String TEXT = "text/plain";
	private static final String ERROR = "ErrorItem";
	
	@Override
	public void customise(OpenAPI openApi) {
		if (openApi.getPaths() != null && !openApi.getPaths().isEmpty()) {
			ModelConverters.getInstance(true).read(ErrorItem.class).forEach(openApi.getComponents()::addSchemas);
			openApi.getPaths().forEach((path, item) -> item.readOperationsMap()
					.forEach((method, operation) -> add(path, method, operation)));
		}
	}
	
	private void add(String path, PathItem.HttpMethod method, Operation operation) {
		boolean login = path.startsWith("/auth/");
		boolean csrf = method != PathItem.HttpMethod.GET;
		boolean role = path.matches("/auth/(student|teacher|manager|admin)/.*");
		if (login || csrf) {
			operation.addSecurityItem(SwaggerConfig.requirement(login, csrf));
		}
		
		// 설명만 작성한 오류는 스프링의 기본 오류 형식으로 응답함
		operation.getResponses().forEach((status, response) -> {
			if (status.compareTo("400") >= 0 && response.getContent() == null) {
				addContent(response, JSON);
			}
		});
		
		// 로그아웃은 계정 상태를 확인하지 않음
		if (login && !path.equals("/auth/Restlogout")) {
			String reason = (csrf ? "" : "로그인하지 않았거나, ") + (role ? "로그인한 역할이 다르거나, " : "");
			append(operation, "302", reason + "탈퇴 또는 휴면 처리된 계정이면 로그인 화면이나 역할의 첫 화면으로 이동", null);
		}
		if (csrf) {
			append(operation, "403", login ? "로그인하지 않았거나 토큰이 올바르지 않음" : "토큰이 올바르지 않음", TEXT);
		}
		if (path.contains("{lectureNo}")) {
			if (path.startsWith("/auth/teacher/")) {
				append(operation, "403", "담당 강좌가 아님", JSON);
			}
			if (path.startsWith("/auth/student/")) {
				append(operation, "403", "수강이 승인된 강좌가 아님", JSON);
			}
			append(operation, "404", "강좌 고유번호가 1 이상의 숫자가 아님", JSON);
		}
	}
	
	// 같은 상태 코드가 이미 있으면 설명과 응답 형식을 이어서 표시
	private void append(Operation operation, String status, String description, String mediaType) {
		ApiResponse response = operation.getResponses().get(status);
		if (response == null) {
			response = new ApiResponse().description(description);
			operation.getResponses().addApiResponse(status, response);
		} else {
			response.setDescription(response.getDescription() + " / " + description);
		}
		if (mediaType != null) {
			addContent(response, mediaType);
		}
	}
	
	private void addContent(ApiResponse response, String mediaType) {
		if (response.getContent() == null) {
			response.setContent(new Content());
		}
		if (!response.getContent().containsKey(mediaType)) {
			Schema<?> schema = mediaType.equals(JSON) ? new Schema<>().$ref(ERROR) : new StringSchema().description("안내 문구");
			response.getContent().addMediaType(mediaType, new MediaType().schema(schema));
		}
	}
}
