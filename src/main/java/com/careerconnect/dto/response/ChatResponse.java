package com.careerconnect.dto.response;

public class ChatResponse {
    private String answer;
    private String model;
    private boolean advisory;

    public static ChatResponse of(String answer, String model) {
        ChatResponse r = new ChatResponse();
        r.answer = answer;
        r.model = model;
        r.advisory = true;
        return r;
    }

    public String getAnswer() { return answer; }
    public String getModel() { return model; }
    public boolean isAdvisory() { return advisory; }
}
