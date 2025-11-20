package net.enjoy.springboot.registrationlogin.controller;

import net.enjoy.springboot.registrationlogin.service.CallService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/calls")
public class CallController {

    private final CallService callService;

    @Autowired
    public CallController(CallService callService) {
        this.callService = callService;
    }

    @PostMapping("/initiate")
    public ResponseEntity<?> initiateCall(@RequestBody Map<String, String> request) {
        try {
            String toNumber = request.get("toNumber");
            String callSid = callService.initiateCall(toNumber);
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "callSid", callSid
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/end/{callSid}")
    public ResponseEntity<?> endCall(@PathVariable String callSid) {
        try {
            callService.endCall(callSid);
            return ResponseEntity.ok(Map.of("status", "success"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        }
    }
}