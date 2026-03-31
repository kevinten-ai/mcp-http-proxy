package com.example.mcpproxy.interfaces.rest;

import com.example.mcpproxy.domain.model.ToolCallResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 *
 * 将Spring验证异常转换为统一的ToolCallResponse格式
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ToolCallResponse> handleValidationException(MethodArgumentNotValidException ex) {
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        ToolCallResponse response = ToolCallResponse.error(errorMessage, "INVALID_REQUEST");
        return ResponseEntity.badRequest().body(response);
    }
}
