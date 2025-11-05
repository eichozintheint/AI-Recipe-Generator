package com.example.airecipeapplication.exception;

// 空入力送信,長すぎる入力に利用するカスタム例外
public class InvalidInputException extends RuntimeException {
	public InvalidInputException(String message) {
		super(message);
	}
}
