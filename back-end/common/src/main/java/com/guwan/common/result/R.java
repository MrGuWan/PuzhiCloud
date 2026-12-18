package com.guwan.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class R<T> {

	private int code;
	private String message;
	private T data;

	public static <T> R<T> ok(T data) {
		return new R<>(0, "ok", data);
	}

	public static <T> R<T> ok(String message, T data) {
		return new R<>(0, message, data);
	}

	public static <T> R<T> fail(String message) {
		return new R<>(1, message, null);
	}

	public static <T> R<T> fail(int code, String message) {
		return new R<>(code, message, null);
	}
}
