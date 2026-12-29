package gd.fintech.lms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

// 주소 Vo

@Data
public class Address {
	@Schema(description = "주소 고유번호 (주소 검색에서는 0)", example = "0")
	private int		id;			// 주소 고유번호
	@Schema(description = "우편번호", example = "06234")
	private String	zipCode;	// 우편번호
	@Schema(description = "시도", example = "서울특별시")
	private	String	province;	// 시도
	@Schema(description = "시군구", example = "강남구")
	private String	city;		// 시군구
	@Schema(description = "읍면")
	private String	town;		// 읍면
	@Schema(description = "도로명", example = "테헤란로")
	private String	street;		// 도로명
	@Schema(description = "건물번호 본번", example = "1")
	private String	building1;	// 건물번호 본번
	@Schema(description = "건물번호 부번", example = "0")
	private String	building2;	// 건물번호 부번
}
