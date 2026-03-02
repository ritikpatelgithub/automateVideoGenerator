package com.automate.vdo.demovdo.controller;

import com.automate.vdo.demovdo.dto.ConversationRequest;
import com.automate.vdo.demovdo.serviceimpl.VoiceServiceImpl;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/voice")
public class VoiceController {
	 private static final String OUTPUT_PATH = "C:\\Users\\patel\\Downloads\\audio\\";

    @Autowired
    private VoiceServiceImpl voiceService;

    // Single Voice API
    @PostMapping("/single")
    public String generateSingleVoice(
            @RequestParam String text,
            @RequestParam String voiceId) throws Exception {

        voiceService.generateVoice(text, voiceId);
        return "Single voice generated successfully!";
    }

    // Conversation API
    @PostMapping("/conversation")
    public String generateConversation(
            @RequestBody ConversationRequest request) throws Exception {
System.out.println("hii");
        voiceService.generateConversation(
                request.getBoyVoiceId(),
                request.getGirlVoiceId(),
                request.getBoyLines(),
                request.getGirlLines()
        );

        return "Conversation generated successfully!";
    }
    
    @PostMapping("/conversationabc")
    private void generateChatASS(String srtFileName, String assFileName) throws Exception {
    	srtFileName="conversation.srt";
    	assFileName= "voice.ass";

        List<String> srtLines = Files.readAllLines(
                Paths.get(OUTPUT_PATH + srtFileName));

        BufferedWriter writer = new BufferedWriter(
                new FileWriter(OUTPUT_PATH + assFileName));

        // ================= HEADER =================
        writer.write("[Script Info]\n");
        writer.write("; Chat-style bubbles with speech tail\n");
        writer.write("ScriptType: v4.00+\n");
        writer.write("PlayResX: 384\n");
        writer.write("PlayResY: 288\n");
        writer.write("ScaledBorderAndShadow: yes\n\n");

        writer.write("[V4+ Styles]\n");
        writer.write("Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, BackColour, Bold, Italic, Underline, StrikeOut, ScaleX, ScaleY, Spacing, Angle, BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding\n");

        writer.write("Style: BubbleBG,Arial,12,&H00FFFFFF,&H00000000,&H00CCCCCC,&H00000000,0,0,0,0,100,100,0,0,1,1,2,7,0,0,0,1\n");
        writer.write("Style: BoyName,Arial,9,&H00FFFFFF,&H00000000,&H002277EE,&H002277EE,1,0,0,0,100,100,0,0,3,4,0,7,0,0,0,1\n");
        writer.write("Style: BoyText,Arial,10,&H00222222,&H00000000,&H00FFFFFF,&H00000000,0,0,0,0,100,100,0,0,3,0,0,7,0,0,0,1\n");
        writer.write("Style: GirlName,Arial,9,&H00FFFFFF,&H00000000,&H00CC3366,&H00CC3366,1,0,0,0,100,100,0,0,3,4,0,7,0,0,0,1\n");
        writer.write("Style: GirlText,Arial,10,&H00222222,&H00000000,&H00FFFFFF,&H00000000,0,0,0,0,100,100,0,0,3,0,0,7,0,0,0,1\n\n");

        writer.write("[Events]\n");
        writer.write("Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text\n");

        boolean isBoy = true; // alternate speaker
        int bubbleY = 10;

        for (int i = 0; i < srtLines.size(); i++) {

            if (srtLines.get(i).contains("-->")) {

                String[] times = srtLines.get(i).split(" --> ");
                String text = srtLines.get(i + 1);

                String start = convertToASSTime(times[0]);
                String end = convertToASSTime(times[1]);

                if (isBoy) {

                    // RIGHT SIDE BUBBLE
                    writer.write("Dialogue: 0," + start + "," + end + ",BubbleBG,,0,0,0,,{\\pos(244," + bubbleY + ")\\p1}m 7 0 l 103 0 b 110 0 110 0 110 7 l 110 33 b 110 40 110 40 103 40 l 20 40 l 15 52 l 10 40 l 7 40 b 0 40 0 40 0 33 l 0 7 b 0 0 0 0 7 0{\\p0}\n");
                    writer.write("Dialogue: 1," + start + "," + end + ",BoyName,,0,0,0,,{\\pos(252," + (bubbleY+2) + ")\\bord4\\shad0}Rahul\n");
                    writer.write("Dialogue: 2," + start + "," + end + ",BoyText,,0,0,0,,{\\pos(252," + (bubbleY+20) + ")\\bord0\\shad0}" + text + "\n");

                } else {

                    // LEFT SIDE BUBBLE
                    writer.write("Dialogue: 0," + start + "," + end + ",BubbleBG,,0,0,0,,{\\pos(30," + bubbleY + ")\\p1}m 7 0 l 103 0 b 110 0 110 0 110 7 l 110 33 b 110 40 110 40 103 40 l 100 40 l 95 52 l 90 40 l 7 40 b 0 40 0 40 0 33 l 0 7 b 0 0 0 0 7 0{\\p0}\n");
                    writer.write("Dialogue: 1," + start + "," + end + ",GirlName,,0,0,0,,{\\pos(38," + (bubbleY+2) + ")\\bord4\\shad0}Aisha\n");
                    writer.write("Dialogue: 2," + start + "," + end + ",GirlText,,0,0,0,,{\\pos(38," + (bubbleY+20) + ")\\bord0\\shad0}" + text + "\n");
                }

                isBoy = !isBoy; // alternate
                bubbleY += 45;  // move next bubble downward
            }
        }

        writer.close();
    }
    
    private String convertToASSTime(String srtTime) {

        return srtTime.replace(",", ".");
    }
}