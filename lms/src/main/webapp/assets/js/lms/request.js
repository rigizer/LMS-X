// 화면에서 보내는 저장, 삭제 요청에 토큰을 붙이는 공통 설정
// jQuery를 여러 번 불러오는 화면에서도 빠지지 않도록 브라우저 기능에 직접 적용함
(function() {
	const setting = document.currentScript.dataset;
	let token = setting.token;
	
	function isSameOrigin(url) {
		return new URL(url, document.baseURI).origin === location.origin;
	}
	
	// 폼을 보내기 전에 현재 로그인 상태와 토큰 확인
	// 로그인이 끊겼거나 다른 계정으로 바뀌었으면 작성한 내용이 사라지지 않도록 보내지 않고 안내
	function checkSession(form) {
		let data;
		try {
			const request = new XMLHttpRequest();
			request.open('GET', setting.context + '/csrfToken', false);
			request.send();
			data = JSON.parse(request.responseText);
		} catch (e) {
			// 확인하지 못했으면 기존 토큰으로 전송
			return true;
		}
		if (setting.loginId && setting.loginId !== data.loginId) {
			if (!data.loginId && form.action.endsWith('/auth/logout')) {
				location.href = setting.context + '/login';
			} else if (!data.loginId) {
				alert('로그인 시간이 만료되었습니다. 새 탭에서 로그인한 뒤 이 화면에서 다시 시도해 주세요.');
			} else {
				alert('다른 계정으로 로그인되어 있어 요청을 보내지 않았습니다. 화면을 새로고침해 주세요.');
			}
			return false;
		}
		token = data.token;
		return true;
	}
	
	// 폼 : 보내기 직전에 현재 토큰으로 변경, 보내면 안 되는 상태이면 false
	function fillToken(form) {
		if ((form.getAttribute('method') || 'get').toLowerCase() !== 'post' || !isSameOrigin(form.getAttribute('action') || '')) {
			return true;
		}
		if (!checkSession(form)) {
			return false;
		}
		let input = form.querySelector('input[name="_csrf"]');
		if (!input) {
			input = document.createElement('input');
			input.type = 'hidden';
			input.name = '_csrf';
			form.appendChild(input);
		}
		input.value = token;
		return true;
	}
	document.addEventListener('submit', function(e) {
		if (!fillToken(e.target)) {
			e.preventDefault();
			e.stopImmediatePropagation();
		}
	}, true);
	const nativeSubmit = HTMLFormElement.prototype.submit;
	HTMLFormElement.prototype.submit = function() {
		if (fillToken(this)) {
			nativeSubmit.call(this);
		}
	};
	
	// 비동기 요청 : 같은 사이트로 보내는 조회가 아닌 요청에만 헤더 추가
	const nativeOpen = XMLHttpRequest.prototype.open;
	const nativeSend = XMLHttpRequest.prototype.send;
	XMLHttpRequest.prototype.open = function(method, url) {
		this.needsToken = !/^(GET|HEAD|OPTIONS)$/i.test(method) && isSameOrigin(url);
		return nativeOpen.apply(this, arguments);
	};
	XMLHttpRequest.prototype.send = function() {
		if (this.needsToken) {
			this.setRequestHeader('X-CSRF-Token', token);
			this.addEventListener('load', function() {
				// 서버의 안내 문구 표시
				if (this.getResponseHeader('X-Notice')) {
					alert(this.responseText);
					refreshToken();
				}
			});
		}
		return nativeSend.apply(this, arguments);
	};
	
	// 뒤로 가기, 다른 탭의 로그인, 세션 만료로 토큰이 바뀌었으면 현재 토큰으로 변경
	function refreshToken() {
		fetch(setting.context + '/csrfToken', { cache : 'no-store', credentials : 'same-origin' })
			.then(function(response) { return response.json(); })
			.then(function(data) {
				// 다른 계정으로 바뀐 경우에는 이전 계정의 화면으로 저장하지 않음
				if (setting.loginId && setting.loginId !== data.loginId) {
					return;
				}
				token = data.token;
			})
			.catch(function() {});
	}
	window.addEventListener('pageshow', function(e) {
		const navigation = performance.getEntriesByType('navigation')[0];
		if (e.persisted || (navigation && navigation.type === 'back_forward')) {
			refreshToken();
		}
	});
	window.addEventListener('focus', refreshToken);
	document.addEventListener('visibilitychange', function() {
		if (!document.hidden) {
			refreshToken();
		}
	});
	
	// 값을 바꾸는 버튼과 링크의 주소를 폼 전송(POST)으로 처리
	window.submitPost = function(url) {
		const form = document.createElement('form');
		form.method = 'post';
		form.action = url;
		form.hidden = true;
		document.body.appendChild(form);
		form.submit();
	};
	document.addEventListener('click', function(e) {
		const button = e.target.closest && e.target.closest('[data-post]');
		if (button) {
			e.preventDefault();
			submitPost(button.dataset.post);
		}
	});
})();
