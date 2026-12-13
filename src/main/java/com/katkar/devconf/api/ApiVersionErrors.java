package com.katkar.devconf.api;

import org.springframework.http.ProblemDetail;
import org.springframework.web.accept.InvalidApiVersionException;
import org.springframework.web.accept.MissingApiVersionException;
import org.springframework.web.accept.NotAcceptableApiVersionException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * A bad API version fails before Spring picks a controller, so the package-scoped
 * {@link ApiExceptionHandler} never sees it. This catches just those errors, wherever
 * they happen, and answers with a problem detail.
 */
@RestControllerAdvice
class ApiVersionErrors {

	@ExceptionHandler({ InvalidApiVersionException.class, MissingApiVersionException.class,
			NotAcceptableApiVersionException.class })
	ProblemDetail badVersion(ResponseStatusException ex) {
		ProblemDetail problem = ex.getBody();
		problem.setDetail(ex.getReason() + " Supported versions are 1 and 2. See /api/versions.");
		return problem;
	}

}
