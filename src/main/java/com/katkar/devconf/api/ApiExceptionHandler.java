package com.katkar.devconf.api;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Errors from the JSON API come back as RFC 9457 problem details.
 * <p>
 * Scoped to this package on purpose. Boot's global switch,
 * {@code spring.mvc.problemdetails.enabled}, would also answer the web pages with
 * JSON, so a browser asking for a missing speaker got {@code application/problem+json}
 * instead of the 404 page.
 */
@RestControllerAdvice(basePackageClasses = ApiExceptionHandler.class)
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

}
