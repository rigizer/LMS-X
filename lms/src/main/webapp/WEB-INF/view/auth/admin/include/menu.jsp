<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!-- 좁은 화면 보완 CSS -->
<link href="${pageContext.request.contextPath}/assets/css/responsive.css" rel="stylesheet" />
<nav class="navbar navbar-vertical fixed-left navbar-expand-md navbar-light bg-white" id="sidenav-main">
	<div class="container-fluid">
		<!-- Toggler -->
		<button class="navbar-toggler" type="button" data-toggle="collapse"
			data-target="#sidenav-collapse-main" aria-controls="sidenav-main"
			aria-expanded="false" aria-label="Toggle navigation">
			<span class="navbar-toggler-icon"></span>
		</button>
		<!-- Brand -->
		<a class="navbar-brand pt-0" href="${pageContext.request.contextPath}/">
			 <img src="${pageContext.request.contextPath}/assets/img/brand/blue.png" class="navbar-brand-img" alt="...">
		</a>
		<!-- User -->
		<ul class="nav align-items-center d-md-none">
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
						<button type="button" class="navbar-toggler" data-toggle="collapse" data-target="#sidenav-collapse-main" aria-controls="sidenav-main" aria-expanded="false" aria-label="Toggle sidenav">
							<span></span>
							<span></span>
						</button>
					</div>
				</div>
			</div>
			<!-- Navigation -->
			<ul class="navbar-nav">
				<li class="nav-item">
					<a class="nav-link " href="${pageContext.request.contextPath}/auth/admin/index/1">
						<i class="ni ni-tv-2 text-primary"></i> 운영자 목록
					</a>
				</li>
				<li class="nav-item">
					<a class="nav-link" href="${pageContext.request.contextPath}/auth/admin/managerQueue/1">
						<i class="ni ni-circle-08 text-pink"></i> 운영자 승인
					</a>
				</li>
			</ul>
		</div>
	</div>
</nav>