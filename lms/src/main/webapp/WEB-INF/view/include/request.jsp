<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!-- 요청 공통 설정 -->
<script src="${pageContext.request.contextPath}/assets/js/lms/request.js" data-context="${pageContext.request.contextPath}" data-token="${sessionScope.csrfToken}" data-login-id="${fn:escapeXml(sessionScope.loginId)}"></script>
