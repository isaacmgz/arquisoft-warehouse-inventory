package co.edu.udea.arquisoft.inventory.shared.config;

import org.springframework.web.accept.ApiVersionHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Copies the API version that served the request into the {@value ApiVersions#HEADER} response header.
 */
class ApiVersionEchoInterceptor implements HandlerInterceptor {

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		if (request.getAttribute(HandlerMapping.API_VERSION_ATTRIBUTE) instanceof ApiVersionHolder holder
				&& holder.hasVersion()) {
			String requested = request.getHeader(ApiVersions.HEADER);
			response.setHeader(ApiVersions.HEADER, requested != null ? requested.trim() : holder.getVersion().toString());
		}
		return true;
	}

}
