package gd.fintech.lms.restcontroller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.common.RequestLimiter;
import gd.fintech.lms.restservice.SignupRestService;
import gd.fintech.lms.vo.Address;
import jakarta.servlet.http.HttpServletRequest;

@RestController
public class SignupRestController {
	@Autowired SignupRestService signupRestService;
	@Autowired private RequestLimiter requestLimiter;

	// 도로명으로 주소찾기
	@GetMapping("/signup/address/{street}/{building1}/{building2}")
	public List<Address> selectAddress(@PathVariable(name="street") String street,
									   @PathVariable(name="building1") String building1,
									   @PathVariable(name="building2") String building2){
		
		Address address = new Address();
		address.setStreet(street);
		address.setBuilding1(building1);
		address.setBuilding2(building2);
		

		return signupRestService.getAddress(address);
		
	}
	// 아이디 중복 체크
	@PostMapping("/signup/accountIdCheck")
	public String selectAccountId(@RequestParam(name="accountId") String accountId, HttpServletRequest request) {
		requestLimiter.checkDuplicate(request.getRemoteAddr());
		
		return signupRestService.checkAccountId(accountId);
	}
	// 이메일 중복 체크
	@PostMapping("/signup/emailCheck")
	public String selectEmail(@RequestParam(name="email") String email, HttpServletRequest request) {
		requestLimiter.checkDuplicate(request.getRemoteAddr());
		
		return signupRestService.checkEmail(email);
	}
}
