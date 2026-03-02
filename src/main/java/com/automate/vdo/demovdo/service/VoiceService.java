package com.automate.vdo.demovdo.service;

import com.automate.vdo.demovdo.dto.VoiceResponse;

public interface VoiceService {
	 VoiceResponse generateVoice(String text, String voiceId) throws Exception;
}
