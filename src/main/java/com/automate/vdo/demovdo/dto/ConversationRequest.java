package com.automate.vdo.demovdo.dto;

public class ConversationRequest {

    private String boyVoiceId;
    private String girlVoiceId;
    private String[] boyLines;
    private String[] girlLines;

    public String getBoyVoiceId() {
        return boyVoiceId;
    }

    public void setBoyVoiceId(String boyVoiceId) {
        this.boyVoiceId = boyVoiceId;
    }

    public String getGirlVoiceId() {
        return girlVoiceId;
    }

    public void setGirlVoiceId(String girlVoiceId) {
        this.girlVoiceId = girlVoiceId;
    }

    public String[] getBoyLines() {
        return boyLines;
    }

    public void setBoyLines(String[] boyLines) {
        this.boyLines = boyLines;
    }

    public String[] getGirlLines() {
        return girlLines;
    }

    public void setGirlLines(String[] girlLines) {
        this.girlLines = girlLines;
    }
}