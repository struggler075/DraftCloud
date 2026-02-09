package ru.optimus.draftcloud.exc;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(DraftNotFoundException.class)
    public ResponseEntity<?> handle(DraftNotFoundException exception) {
        return ResponseEntity.ok().body(Map.of("success", false, "message", exception.getMessage()));
    }
}
