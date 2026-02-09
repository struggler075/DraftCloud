package ru.optimus.draftcloud.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.optimus.draftcloud.dto.DraftDto;
import ru.optimus.draftcloud.service.DraftService;

import java.util.Map;

@RequestMapping("/draft")
@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173",
        allowedHeaders = "*",
        allowCredentials = "true",
        methods = {RequestMethod.GET, RequestMethod.OPTIONS, RequestMethod.POST})
public class DraftController {

    private final DraftService draftService;


    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createDraft(@Valid @RequestBody DraftDto draftDto, BindingResult bindingResult,
                                                           @RequestHeader("X-User-Key") String userKey, @RequestHeader("X-Request-ID") String requestID) {
        return draftService.create(draftDto, bindingResult, userKey, requestID);
    }

    @GetMapping("/find/{key}")
    public ResponseEntity<Map<String, Object>> findDraft(@PathVariable String key) {
        return draftService.findDraft(key);
    }

    @GetMapping("/total")
    public ResponseEntity<Long> total() {
        return ResponseEntity.ok(draftService.count());
    }

    @GetMapping("/per_day")
    public ResponseEntity<Long> totalPerDay(){
        return draftService.findTotalPerDay();
    }

    @GetMapping("/bucket")
    public ResponseEntity<Long> bucketValue(@RequestHeader("X-User-Key") String userKey){
        return draftService.bucketValue(userKey);
    }
}
