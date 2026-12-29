package gd.fintech.lms.manager.restcontroller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.manager.restservice.ManagerLectureRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "운영자 강좌", description = "강좌 정원 확인")
@RestController
@RequiredArgsConstructor
public class ManagerLectureRestController {
	private final ManagerLectureRestService managerLectureRestService;
	
	// 강좌의 인원이 다 찼는지
	@Operation(summary = "강좌 정원 여유 확인")
	@ApiResponse(responseCode = "200", description = "학생을 더 받을 수 있으면 true, 정원이 찼으면 false", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "학생 수가 숫자가 아님", content = @Content)
	@ApiResponse(responseCode = "404", description = "없는 강좌", content = @Content)
	@GetMapping("auth/manager/lecture/{lectureNo}/isLectureTotalFull/{studentCnt}")
	public boolean isLectureTotalFull(@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name="lectureNo") int lectureNo,
			@Parameter(description = "현재 학생 수", example = "3") @PathVariable(name="studentCnt") int studentCnt) {
		
		// 강좌의 최대 인원 가져오기
		int lectureTotal = managerLectureRestService.selectLectureTotal(lectureNo);
		
		// 인원이 다 찼을경우
		if(lectureTotal <= studentCnt) {
			return false;
		}
		
		// 인원이 다 안찼을 경우
		return true;
	}
}
