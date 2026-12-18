package com.guwan.base.exception;

import com.guwan.common.exception.BizException;
import com.guwan.common.result.R;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(BizException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public R<Void> handleBiz(BizException ex) {
		return R.fail(ex.getCode(), ex.getMessage());
	}

	@ExceptionHandler({BadCredentialsException.class, AuthenticationException.class})
	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	public R<Void> handleAuth(RuntimeException ex) {
		return R.fail(401, "认证失败：" + ex.getMessage());
	}

	@ExceptionHandler(AccessDeniedException.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public R<Void> handleAccessDenied(AccessDeniedException ex) {
		return R.fail(403, "无权限访问");
	}

	@ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public R<Void> handleValid(Exception ex) {
		String message;
		if (ex instanceof MethodArgumentNotValidException manv) {
			message = manv.getBindingResult().getFieldErrors().stream()
					.map(err -> err.getField() + " " + err.getDefaultMessage())
					.collect(Collectors.joining("; "));
		} else if (ex instanceof BindException be) {
			message = be.getBindingResult().getFieldErrors().stream()
					.map(err -> err.getField() + " " + err.getDefaultMessage())
					.collect(Collectors.joining("; "));
		} else {
			message = "参数校验失败";
		}
		return R.fail(message);
	}

	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public R<Void> handleOther(Exception ex) {
		return R.fail(500, ex.getMessage() == null ? "服务器异常" : ex.getMessage());
	}
}
