package com.projecty.platform.common.security.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks an endpoint that an API key may call. It is the only list of such endpoints: a key calling anything else gets
 * 403 {@code API_KEY_ENDPOINT_NOT_ALLOWED}, and the public API docs show exactly the marked endpoints.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface PublicApi {

}
