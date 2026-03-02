package com.automate.vdo.demovdo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VoiceResponse {
    private byte[] audioBytes;
    private String srtContent;
}