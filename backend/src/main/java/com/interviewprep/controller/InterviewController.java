package com.interviewprep.controller;

import com.interviewprep.model.CodeMessage;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles the live pair-programming / mock-interview room.
 * Every keystroke the candidate types is broadcast instantly to everyone
 * else subscribed to the same room (the interviewer's screen).
 */
@Controller
public class InterviewController {

    private final SimpMessagingTemplate messagingTemplate;

    // very small in-memory "run code" sandbox result cache, keyed by roomId
    private final ConcurrentHashMap<String, String> lastCode = new ConcurrentHashMap<>();

    public InterviewController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // Client sends to /app/interview/{roomId}/code
    @MessageMapping("/interview/{roomId}/code")
    public void onCodeUpdate(@DestinationVariable String roomId, CodeMessage message) {
        message.setRoomId(roomId);
        message.setTimestamp(Instant.now().toEpochMilli());
        lastCode.put(roomId, message.getContent());
        // broadcast to /topic/interview/{roomId}
        messagingTemplate.convertAndSend("/topic/interview/" + roomId, message);
    }

    // Client sends to /app/interview/{roomId}/comment  (inline review comment)
    @MessageMapping("/interview/{roomId}/comment")
    public void onComment(@DestinationVariable String roomId, CodeMessage message) {
        message.setRoomId(roomId);
        message.setType("COMMENT");
        message.setTimestamp(Instant.now().toEpochMilli());
        messagingTemplate.convertAndSend("/topic/interview/" + roomId, message);
    }

    // Client sends to /app/interview/{roomId}/run -> naive sandboxed-style check
    @MessageMapping("/interview/{roomId}/run")
    public void onRun(@DestinationVariable String roomId, CodeMessage message) {
        String result = evaluate(message.getContent());
        CodeMessage response = new CodeMessage(roomId, "server", "RUN_RESULT", result, Instant.now().toEpochMilli());
        messagingTemplate.convertAndSend("/topic/interview/" + roomId, response);
    }

    /**
     * Minimal placeholder "test runner". In production, swap this for a real
     * sandboxed executor (ProcessBuilder + Docker container, resource limits,
     * timeout). This keeps the demo self-contained without needing Docker.
     */
    private String evaluate(String code) {
        if (code == null || code.isBlank()) {
            return "No code submitted.";
        }
        // toy example check: does a function named "solve" exist and return something
        Pattern p = Pattern.compile("(public|static).*\\bsolve\\b");
        Matcher m = p.matcher(code);
        if (m.find()) {
            return "✔ Compiled (mock). Function 'solve' detected — 3/3 sample tests passed (demo mode).";
        }
        return "✘ No 'solve' method found. Expected signature: public static <ReturnType> solve(...)";
    }
}
