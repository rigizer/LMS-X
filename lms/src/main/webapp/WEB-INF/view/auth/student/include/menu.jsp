<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!-- 좁은 화면 보완 CSS -->
<link href="${pageContext.request.contextPath}/assets/css/responsive.css" rel="stylesheet" />
<nav class="navbar navbar-vertical fixed-left navbar-expand-md navbar-light bg-white" id="sidenav-main">
	<div class="container-fluid">
		<!-- Navigation -->
		<!-- Toggler -->
		<button class="navbar-toggler" type="button" data-toggle="collapse" data-target="#sidenav-collapse-main" aria-controls="sidenav-main" aria-expanded="false" aria-label="Toggle navigation">
			<span class="navbar-toggler-icon"></span>
		</button>
		
		<!-- Brand -->
		<a class="navbar-brand pt-0" href="${pageContext.request.contextPath}/auth/student/index/1">
			<img src="${pageContext.request.contextPath}/assets/img/brand/blue.png" class="navbar-brand-img">
		</a>
		
		<!-- User -->
		<ul class="nav align-items-center d-md-none">
			<li class="nav-item dropdown">
				<a class="nav-link nav-link-icon" href="#" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
					<i class="ni ni-bell-55"></i>
				</a>
				<div class="dropdown-menu dropdown-menu-arrow dropdown-menu-right" aria-labelledby="navbar-default_dropdown_1">
					<a class="dropdown-item" href="#">Action</a>
					<a class="dropdown-item" href="#">Another action</a>
					<div class="dropdown-divider"></div>
					<a class="dropdown-item" href="#">Something else here</a>
				</div>
			</li>
			<li class="nav-item dropdown">
				<a class="nav-link" href="#" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
					<div class="media align-items-center">
						<span class="avatar avatar-sm rounded-circle">
							<img src="${pageContext.request.contextPath}/resource/mypageImage/${empty sessionScope.loginImage ? 'default.png' : fn:escapeXml(sessionScope.loginImage)}">
						</span>
					</div>
				</a>
				<div class="dropdown-menu dropdown-menu-arrow dropdown-menu-right">
					<div class="dropdown-header noti-title">
						<h6 class="text-overflow m-0">환영합니다!</h6>
					</div>
					<a href="${pageContext.request.contextPath}/auth/student/mypage/mypageOne" class="dropdown-item">
						<i class="ni ni-single-02"></i>
						<span>마이페이지</span>
					</a>
					<div class="dropdown-divider"></div>
					<a href="#" data-post="${pageContext.request.contextPath}/auth/logout" class="dropdown-item">
						<i class="ni ni-user-run"></i>
						<span>로그아웃</span>
					</a>
				</div>
			</li>
		</ul>
		
		<!-- Collapse -->
		<div class="collapse navbar-collapse" id="sidenav-collapse-main">
			<!-- Collapse header -->
			<div class="navbar-collapse-header d-md-none">
				<div class="row">
					<div class="col-6 collapse-brand">
						<a href="#">
							<img src="${pageContext.request.contextPath}/assets/img/brand/blue.png">
						</a>
					</div>
					<div class="col-6 collapse-close">
						<button type="button" class="navbar-toggler" data-toggle="collapse"
							data-target="#sidenav-collapse-main" aria-controls="sidenav-main"
							aria-expanded="false" aria-label="Toggle sidenav">
							<span></span> <span></span>
						</button>
					</div>
				</div>
			</div>
			
			<!-- Form -->
			<form class="mt-4 mb-3 d-md-none">
				<div class="input-group input-group-rounded input-group-merge">
					<input type="search"
						class="form-control form-control-rounded form-control-prepended"
						placeholder="Search" aria-label="Search">
					<div class="input-group-prepend">
						<div class="input-group-text">
							<span class="fa fa-search"></span>
						</div>
					</div>
				</div>
			</form>
			<ul class="navbar-nav">
				<!-- 학생 Index -->
				<li class="nav-item">
					<a class="nav-link" href="${pageContext.request.contextPath}/auth/student/index/1"> <i
						class="ni ni-tv-2 text-primary"></i>
						LMS 홈
					</a>
				</li>
				
				<!-- 수강 신청 -->
				<li class="nav-item">
					<a class="nav-link" href="${pageContext.request.contextPath}/auth/student/lecture/lectureList/1">
						<i class="ni ni-planet text-blue"></i>
						수강 신청
					</a>
				</li>
				
				<!-- LMS 공지사항 -->
				<li class="nav-item">
					<a class="nav-link" href="${pageContext.request.contextPath}/auth/student/lmsNotice/lmsNoticeList/1">
						<i class="ni ni-bullet-list-67 text-red"></i>
						LMS 공지사항
					</a>
				</li>
				
				<!-- 쪽지 -->
				<li class="nav-item">
					<a class="nav-link" href="${pageContext.request.contextPath}/auth/student/note/noteReceiveList/1">
						<i class="far fa-envelope"></i>
						쪽지 &nbsp;
						<span class="badge badge-danger">${noteNotReadReceiveCount}</span>
					</a>
				</li>
				
				<!-- 채팅 -->
				<li class="nav-item">
					<a class="nav-link" href="${pageContext.request.contextPath}/auth/chatroomList">
						<i class="fa fa-comments" aria-hidden="true"></i>
						채팅
					</a>
				</li>
				
				<!-- 마이페이지 -->
				<li class="nav-item">
					<a class="nav-link" href="${pageContext.request.contextPath}/auth/student/mypage/mypageOne">
						<i class="ni ni-circle-08 text-pink"></i>
						마이페이지 
					</a>
				</li>
				
				<!-- 시스템 FAQ -->
				<li class="nav-item">
					<a class="nav-link" href="${pageContext.request.contextPath}/auth/student/faq/faqList/1">
						<i class="far fa-question-circle"></i>
						시스템 FAQ
					</a>
				</li>
			</ul>
			<hr class="my-3">
		</div>
    </div>	
</nav>   		