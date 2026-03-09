package com.deloitte.fms.config;

import jakarta.servlet.ServletRegistration;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebConfig extends AbstractAnnotationConfigDispatcherServletInitializer{

	// No root config classes.
	@Override
	protected Class<?>[] getRootConfigClasses() {
		return null;
	}

	// Register servlet config classes.
	@Override
	protected Class<?>[] getServletConfigClasses() {
		return new Class[] {AppConfig.class};
	}

	// Map dispatcher to root.
	@Override
	protected String[] getServletMappings() {
		return new String[] {"/"};
	}

	// Enable 404 exception routing.
	@Override
	protected void customizeRegistration(ServletRegistration.Dynamic registration) {
		registration.setInitParameter("throwExceptionIfNoHandlerFound", "true");
	}

}

