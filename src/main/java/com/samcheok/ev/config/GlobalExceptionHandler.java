package com.samcheok.ev.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException ex, Model model) {
        log.warn("Validation/business error: {}", ex.getMessage());
        model.addAttribute("errorTitle", "입력값 또는 권한 오류");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(SecurityException.class)
    public String handleSecurity(SecurityException ex, Model model) {
        log.warn("Authorization error: {}", ex.getMessage());
        model.addAttribute("errorTitle", "접근 권한 없음");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrity(DataIntegrityViolationException ex, Model model) {
        log.warn("DB integrity error: {}", ex.getMessage());
        model.addAttribute("errorTitle", "데이터베이스 무결성 제약조건 위반");
        model.addAttribute("errorMessage", "중복된 ID이거나 외래키/CHECK 제약조건을 위반했습니다.");
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneral(Exception ex, Model model) {
        log.error("Unexpected error", ex);
        model.addAttribute("errorTitle", "시스템 오류");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }
}
