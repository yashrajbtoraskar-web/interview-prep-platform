package com.interviewprep.model;

/**
 * Payload exchanged over WebSocket between interviewer & candidate.
 * type: "CODE_UPDATE" | "COMMENT" | "JOIN" | "RUN_RESULT"
 */
public class CodeMessage {
    private String roomId;
    private String sender;   // "interviewer" or "candidate"
    private String type;
    private String content;  // code text, or comment text, or run output
    private long timestamp;

    public CodeMessage() {}

    public CodeMessage(String roomId, String sender, String type, String content, long timestamp) {
        this.roomId = roomId;
        this.sender = sender;
        this.type = type;
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
