package com.automate.vdo.demovdo.serviceimpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.*;

@Service
public class VoiceServiceImpl {

    private static final String API_KEY = "xxxxxxxxxxxxxxxxxxx";
    private static final String OUTPUT_PATH = "C:\\Users\\patel\\Downloads\\audio\\";

    // ================= SINGLE VOICE =================
    public void generateVoice(String text, String voiceId) throws Exception {

        byte[] audio = callElevenLabs(text, voiceId);

        // Save MP3
        Files.write(Paths.get(OUTPUT_PATH + "voice.mp3"), audio);

        // Generate SRT
        generateSRT(text, "voice.srt");

        // Generate ASS
        generateASS("voice.srt", "voice.ass");
    }

    // ================= CONVERSATION =================
    public void generateConversation(
            String boyVoiceId,
            String girlVoiceId,
            String[] boyLines,
            String[] girlLines
    ) throws Exception {

        ByteArrayOutputStream finalAudio = new ByteArrayOutputStream();
        List<String> subtitles = new ArrayList<>();

        int counter = 1;

        for (int i = 0; i < boyLines.length; i++) {

            byte[] boyAudio = callElevenLabs(boyLines[i], boyVoiceId);
            finalAudio.write(boyAudio);
            subtitles.add(counter++ + "||" + boyLines[i]);

            if (i < girlLines.length) {
                byte[] girlAudio = callElevenLabs(girlLines[i], girlVoiceId);
                finalAudio.write(girlAudio);
                subtitles.add(counter++ + "||" + girlLines[i]);
            }
        }

        Files.write(Paths.get(OUTPUT_PATH + "conversation.mp3"), finalAudio.toByteArray());

        generateConversationSRT(subtitles, "conversation.srt");
        generateASS("conversation.srt", "conversation.ass");
    }

    // ================= ELEVENLABS CALL =================
    private byte[] callElevenLabs(String text, String voiceId) throws Exception {

        OkHttpClient client = new OkHttpClient();
        ObjectMapper mapper = new ObjectMapper();

        Map<String, Object> bodyMap = new HashMap<>();
        bodyMap.put("text", text);
        bodyMap.put("model_id", "eleven_multilingual_v2");

        String requestBody = mapper.writeValueAsString(bodyMap);

        Request request = new Request.Builder()
                .url("https://api.elevenlabs.io/v1/text-to-speech/" + voiceId)
                .addHeader("xi-api-key", API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(
                        requestBody,
                        MediaType.parse("application/json")
                ))
                .build();

        Response response = client.newCall(request).execute();

        if (!response.isSuccessful()) {
            throw new RuntimeException("ElevenLabs Error: " + response.body().string());
        }

        return response.body().bytes();
    }

    // ================= SIMPLE SRT =================
    private void generateSRT(String text, String fileName) throws Exception {

        BufferedWriter writer = new BufferedWriter(
                new FileWriter(OUTPUT_PATH + fileName));

        writer.write("1\n");
        writer.write("00:00:00,000 --> 00:00:05,000\n");
        writer.write(text + "\n\n");

        writer.close();
    }

    // ================= CONVERSATION SRT =================
    private void generateConversationSRT(List<String> subtitles, String fileName) throws Exception {

        BufferedWriter writer = new BufferedWriter(
                new FileWriter(OUTPUT_PATH + fileName));

        int seconds = 0;

        for (String entry : subtitles) {

            String[] parts = entry.split("\\|\\|");
            String index = parts[0];
            String text = parts[1];

            writer.write(index + "\n");
            writer.write(formatTime(seconds) + " --> " + formatTime(seconds + 4) + "\n");
            writer.write(text + "\n\n");

            seconds += 4;
        }

        writer.close();
    }

    // ================= TIME FORMAT =================
    private String formatTime(int seconds) {
        Duration duration = Duration.ofSeconds(seconds);
        long hrs = duration.toHours();
        long mins = duration.toMinutes() % 60;
        long secs = duration.getSeconds() % 60;

        return String.format("%02d:%02d:%02d,000", hrs, mins, secs);
    }

    // ================= ASS FILE =================
    private void generateASS(String srtFileName, String assFileName) throws Exception {

        List<String> srtLines = Files.readAllLines(
                Paths.get(OUTPUT_PATH + srtFileName));

        BufferedWriter writer = new BufferedWriter(
                new FileWriter(OUTPUT_PATH + assFileName));

        writer.write("[Script Info]\n");
        writer.write("ScriptType: v4.00+\n");
        writer.write("PlayResX: 384\n");
        writer.write("PlayResY: 288\n\n");

        writer.write("[V4+ Styles]\n");
        writer.write("Format: Name, Fontname, Fontsize, PrimaryColour, OutlineColour, Bold, Italic, Alignment\n");
        writer.write("Style: Default,Arial,18,&H00FFFFFF,&H00000000,0,0,2\n\n");

        writer.write("[Events]\n");
        writer.write("Format: Layer, Start, End, Style, Text\n");

        for (int i = 0; i < srtLines.size(); i++) {

            if (srtLines.get(i).contains("-->")) {

                String timeLine = srtLines.get(i);
                String text = srtLines.get(i + 1);

                String[] times = timeLine.split(" --> ");

                writer.write("Dialogue: 0,"
                        + convertToASSTime(times[0]) + ","
                        + convertToASSTime(times[1])
                        + ",Default," + text + "\n");
            }
        }

        writer.close();
    }
    private void generateASS1(String srtFileName, String assFileName) throws Exception {

        List<String> srtLines = Files.readAllLines(
                Paths.get(OUTPUT_PATH + srtFileName));

        BufferedWriter writer = new BufferedWriter(
                new FileWriter(OUTPUT_PATH + assFileName));

        writer.write("[Script Info]\n");
        writer.write("ScriptType: v4.00+\n");
        writer.write("PlayResX: 384\n");
        writer.write("PlayResY: 288\n\n");

        writer.write("[V4+ Styles]\n");
        writer.write("Format: Name, Fontname, Fontsize, PrimaryColour, OutlineColour, Bold, Italic, Alignment\n");
        writer.write("Style: Default,Arial,18,&H00FFFFFF,&H00000000,0,0,2\n\n");

        writer.write("[Events]\n");
        writer.write("Format: Layer, Start, End, Style, Text\n");

        for (int i = 0; i < srtLines.size(); i++) {

            if (srtLines.get(i).contains("-->")) {

                String timeLine = srtLines.get(i);
                String text = srtLines.get(i + 1);

                String[] times = timeLine.split(" --> ");

                writer.write("Dialogue: 0,"
                        + convertToASSTime(times[0]) + ","
                        + convertToASSTime(times[1])
                        + ",Default," + text + "\n");
            }
        }

        writer.close();
    }

    private String convertToASSTime(String srtTime) {

        return srtTime.replace(",", ".");
    }
}