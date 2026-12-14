package com.example.smartphone.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Messages without a server mod: sending uses vanilla "/msg", and the thread list is built by parsing
 * vanilla's whisper lines. Servers that rewrite whisper formats (chat plugins) will need their own patterns.
 */
public final class Inbox {
    public record Msg(boolean mine, String text, long time) {}

    private static final Pattern IN  = Pattern.compile("^(\\S+) whispers to you: (.*)$");
    private static final Pattern OUT = Pattern.compile("^You whisper to (\\S+): (.*)$");

    /** Insertion-ordered; a thread is moved to the end whenever it gets a message (most recent last). */
    public static final Map<String, List<Msg>> THREADS = new LinkedHashMap<>();

    public static void onGameMessage(String line) {
        Matcher m = IN.matcher(line);
        if (m.matches()) {
            add(m.group(1), new Msg(false, m.group(2), System.currentTimeMillis()));
            if (PhoneSettings.get().sounds) {
                Minecraft.getInstance().getSoundManager()
                        .play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME, 1.0f));
            }
            return;
        }
        m = OUT.matcher(line);
        if (m.matches()) add(m.group(1), new Msg(true, m.group(2), System.currentTimeMillis()));
    }

    private static void add(String who, Msg msg) {
        List<Msg> list = THREADS.remove(who);
        if (list == null) list = new ArrayList<>();
        list.add(msg);
        THREADS.put(who, list);
    }

    public static void send(String who, String text) {
        var conn = Minecraft.getInstance().getConnection();
        if (conn == null || text.isBlank()) return;
        conn.sendCommand("msg " + who + " " + text.strip());
    }

    /** Threads, newest first. */
    public static List<String> recentNames() {
        List<String> names = new ArrayList<>(THREADS.keySet());
        java.util.Collections.reverse(names);
        return names;
    }
}
