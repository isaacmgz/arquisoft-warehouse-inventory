package co.edu.udea.arquisoft.inventory.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * MVC configuration: API versioning, CORS for the frontend and echo of the served API version.
 * <p>
 * Versioning uses the Spring Framework 7 built-in support with the custom request header
 * {@value ApiVersions#HEADER}. The header is required and only the versions in {@link ApiVersions#SUPPORTED} are
 * accepted; anything else is rejected with {@code 400 Bad Request}.
 */
@Configuration(proxyBeanMethods = false)
public class WebConfig implements WebMvcConfigurer {

	@Override
	public void configureApiVersioning(ApiVersionConfigurer configurer) {
		configurer
			// Browsers never send custom headers on CORS preflight requests, so map them to the baseline version.
			.useVersionResolver(request -> CorsUtils.isPreFlightRequest(request) ? ApiVersions.V1 : null)
			.useRequestHeader(ApiVersions.HEADER)
			.setVersionRequired(true)
			.detectSupportedVersions(false)
			.addSupportedVersions(ApiVersions.SUPPORTED);
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**")
			.allowedOriginPatterns("*")
			.allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
			.allowedHeaders("*")
			.exposedHeaders(HttpHeaders.LOCATION, ApiVersions.HEADER)
			.maxAge(3600);
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new ApiVersionEchoInterceptor()).addPathPatterns("/api", "/api/**");
	}

}
