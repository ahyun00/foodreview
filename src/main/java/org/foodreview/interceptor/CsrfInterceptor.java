package org.foodreview.interceptor;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class CsrfInterceptor implements HandlerInterceptor {
	
	@Override
	public boolean preHandle(
					HttpServletRequest request,
					HttpServletResponse response,
					Object handler) throws Exception {
		
		String method = request.getMethod();
		
		// 조회 요청
		if ("GET".equals(method) 
						|| "HEAD".equals(method) 
						|| "OPTIONS".equals(method)) {
			
			HttpSession session = request.getSession();
			
			// 세션에 토큰이 없으면 새로 생성
			if (session.getAttribute("csrfToken") == null) {
				session.setAttribute(
							"csrfToken",
							UUID.randomUUID().toString());
			}
			
			return true;
		}
		
		// 데이터 변경 요청
		HttpSession session = request.getSession(false);
		
		// 기존 세션이 없으면 차단
		if (session == null) {
			response.sendError(403);
			return false;
		}
		
		// 세션에 저장된 원본 토큰
		String sessionToken = 
						(String) session.getAttribute("csrfToken");
		
		// HTTP 헤더에서 토큰 가져오기
		String requestToken = 
					request.getHeader("X-CSRF-TOKEN");
		
		// 헤더에 토큰이 없으면 Form에서 가져오기
		if (requestToken == null) {
			requestToken = request.getParameter("_csrf");
		}
		
		// 토큰이 없거나 일치하지 않으면 차단
		if (sessionToken == null || !sessionToken.equals(requestToken) ) {
			
			response.sendError(403);
			return false;
		}
		
		// 검증 성공
		return true;
	}
}






