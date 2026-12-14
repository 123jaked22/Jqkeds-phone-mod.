package com.example.smartphone.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PhoneScreen extends Screen {
    private enum Page { HOME, SETTINGS, COLORS, MESSAGES, CHAT, PHONE, SOON }

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }
    private record AppIcon(String label, String glyph, int color, Page target) {}

    private static final int[] CASE_COLORS = {
            0xFFE53935, 0xFFF2F2F7, 0xFF2962FF, 0xFF7C3AED, 0xFF2E9E4F, 0xFFE9548F,
            0xFFFF8F00, 0xFFFFD60A, 0xFF4FC3F7, 0xFF8D5A3B, 0xFF4A1018, 0xFF2B2B30 };

    private static final AppIcon[] APPS = {
            new AppIcon("Instacraft", "I", 0xFFE1306C, Page.SOON),
            new AppIcon("Flash",      "F", 0xFFFFD60A, Page.SOON),
            new AppIcon("Tube",       "T", 0xFF7B2FF7, Page.SOON),
            new AppIcon("Maps",       "M", 0xFF34A853, Page.SOON),
            new AppIcon("Chat",       "#", 0xFF5865F2, Page.SOON) };
    private static final AppIcon[] DOCK = {
            new AppIcon("Phone",    "P", 0xFF34C759, Page.PHONE),
            new AppIcon("Messages", "M", 0xFF34C759, Page.MESSAGES),
            new AppIcon("Camera",   "C", 0xFF8E8E93, Page.SOON),
            new AppIcon("Settings", "S", 0xFF8E8E93, Page.SETTINGS) };

    private final List<Hit> hits = new ArrayList<>();
    private Page page = Page.HOME;
    private Page soonFor = Page.SOON;
    private String soonName = "";
    private String chatWith = "";
    private boolean phoneContactsTab = false;
    private EditBox box;

    // phone geometry (set in init)
    private int px, py, pw, ph, sx, sy, sw, sh;

    public PhoneScreen() { super(Component.literal("Smartphone")); }

    @Override
    protected void init() {
        ph = Math.min(height - 16, 330);
        pw = ph * 9 / 19;
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        int bezel = 3;
        sx = px + bezel; sy = py + bezel; sw = pw - bezel * 2; sh = ph - bezel * 2;

        PhoneClient.sendState(true);

        box = new EditBox(font, sx + 4, sy + sh - 26, sw - 8, 12, Component.literal("Message"));
        box.setMaxLength(256);
        box.setVisible(false);
        addRenderableWidget(box);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void removed() { PhoneClient.sendState(false); super.removed(); }

    /** Light dim instead of vanilla's blur so the world stays visible behind the phone. */
    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0x55000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        hits.clear();
        Ui u = new Ui(g, font);

        u.round(px, py, pw, ph, PhoneSettings.get().caseColor);           // case
        u.round(sx, sy, sw, sh, 0xFF000000);                              // screen
        if (page == Page.HOME) wallpaper(u);

        box.setVisible(page == Page.CHAT);
        switch (page) {
            case HOME     -> home(u);
            case SETTINGS -> settings(u);
            case COLORS   -> colors(u);
            case MESSAGES -> messages(u);
            case CHAT     -> chat(u);
            case PHONE    -> phone(u);
            case SOON     -> soon(u);
        }
        statusBar(u, page == Page.HOME);

        if (page != Page.HOME) {                                          // home bar = go home
            int bw = sw / 3, bx = sx + (sw - bw) / 2, by = sy + sh - 5;
            u.rect(bx, by, bw, 2, 0xFFFFFFFF);
            hits.add(new Hit(sx, sy + sh - 10, sw, 10, () -> go(Page.HOME)));
        }
        super.render(g, mx, my, pt);                          // draws the EditBox on top
    }

    // ---- chrome ------------------------------------------------------------------------------
    private void wallpaper(Ui u) {
        int bands = 48;
        for (int i = 0; i < bands; i++) {
            float t = i / (float) (bands - 1);
            int r = (int) (46 + 20 * t), gr = (int) (24 + 8 * t), b = (int) (80 - 45 * t);
            u.rect(sx, sy + i * sh / bands, sw, sh / bands + 1, 0xFF000000 | r << 16 | gr << 8 | b);
        }
    }

    private void statusBar(Ui u, boolean onWallpaper) {
        var fmt = DateTimeFormatter.ofPattern(PhoneSettings.get().time24 ? "HH:mm" : "h:mm");
        u.text(LocalTime.now().format(fmt), sx + 8, sy + 3, 0xFFFFFFFF);
        int bx = sx + sw - 20;                                           // battery
        u.rect(bx, sy + 4, 12, 6, 0xFFFFFFFF);
        u.rect(bx + 12, sy + 6, 1, 2, 0xFFFFFFFF);
        for (int i = 0; i < 4; i++) u.rect(bx - 22 + i * 3, sy + 9 - i * 2, 2, 1 + i * 2, 0xFFFFFFFF); // signal
    }

    private void go(Page p) { page = p; setFocused(null); }

    private void header(Ui u, String title, Page back) {
        u.text(title, sx + 8, sy + 16, 0xFFFFFFFF);
        if (back != null) {
            u.text("<", sx + sw - 14, sy + 16, 0xFF0A84FF);
            hits.add(new Hit(sx + sw - 20, sy + 12, 20, 14, () -> go(back)));
        }
    }

    private void icon(Ui u, AppIcon a, int x, int y, int size) {
        u.round(x, y, size, size, a.color);
        u.center(a.glyph, x + size / 2, y + size / 2 - 4, 0xFFFFFFFF);
        hits.add(new Hit(x, y, size, size, () -> {
            if (a.target == Page.SOON) { soonName = a.label; go(Page.SOON); } else go(a.target);
        }));
    }

    // ---- pages -------------------------------------------------------------------------------
    private void home(Ui u) {
        int cell = (sw - 12) / 4, size = cell - 6;
        for (int i = 0; i < APPS.length; i++)
            icon(u, APPS[i], sx + 6 + (i % 4) * cell + 3, sy + 22 + (i / 4) * (cell + 4), size);

        int dockH = size + 10;
        u.round(sx + 4, sy + sh - dockH - 6, sw - 8, dockH, 0x66FFFFFF);
        for (int i = 0; i < DOCK.length; i++)
            icon(u, DOCK[i], sx + 6 + i * cell + 3, sy + sh - dockH - 1, size);
    }

    private void soon(Ui u) {
        header(u, soonName, Page.HOME);
        u.center("Not built yet", sx + sw / 2, sy + sh / 2 - 8, 0xFFFFFFFF);
        u.center("(needs server-side data)", sx + sw / 2, sy + sh / 2 + 4, 0xFF8E8E93);
    }

    private void toggleRow(Ui u, int y, String label, boolean on, Runnable flip) {
        u.round(sx + 4, y, sw - 8, 16, 0xFF1C1C1E);
        u.text(label, sx + 10, y + 4, 0xFFFFFFFF);
        int tx = sx + sw - 30;
        u.round(tx, y + 3, 20, 10, on ? 0xFF34C759 : 0xFF3A3A3C);
        u.rect(on ? tx + 11 : tx + 1, y + 4, 8, 8, 0xFFFFFFFF);
        hits.add(new Hit(sx + 4, y, sw - 8, 16, flip));
    }

    private void settings(Ui u) {
        header(u, "Settings", Page.HOME);
        PhoneSettings s = PhoneSettings.get();
        int y = sy + 34;
        toggleRow(u, y, "Sounds", s.sounds, () -> { s.sounds = !s.sounds; PhoneSettings.save(); });
        y += 19;
        toggleRow(u, y, "24-hour clock", s.time24, () -> { s.time24 = !s.time24; PhoneSettings.save(); });
        y += 19;
        u.round(sx + 4, y, sw - 8, 16, 0xFF1C1C1E);
        u.text("Phone case colour", sx + 10, y + 4, 0xFFFFFFFF);
        u.rect(sx + sw - 20, y + 4, 8, 8, s.caseColor);
        hits.add(new Hit(sx + 4, y, sw - 8, 16, () -> go(Page.COLORS)));
    }

    private void colors(Ui u) {
        header(u, "Case colour", Page.SETTINGS);
        int cell = (sw - 12) / 4, size = cell - 6;
        for (int i = 0; i < CASE_COLORS.length; i++) {
            int x = sx + 6 + (i % 4) * cell + 3, y = sy + 36 + (i / 4) * (cell + 2);
            boolean sel = CASE_COLORS[i] == PhoneSettings.get().caseColor;
            if (sel) u.round(x - 2, y - 2, size + 4, size + 4, 0xFFFFFFFF);
            u.round(x, y, size, size, CASE_COLORS[i]);
            final int c = CASE_COLORS[i];
            hits.add(new Hit(x, y, size, size, () -> { PhoneSettings.get().caseColor = c; PhoneSettings.save(); }));
        }
    }

    private List<String> onlineNames() {
        List<String> names = new ArrayList<>();
        var conn = Minecraft.getInstance().getConnection();
        if (conn == null) return names;
        String me = Minecraft.getInstance().player == null ? "" : Minecraft.getInstance().player.getName().getString();
        for (PlayerInfo info : conn.getOnlinePlayers()) {
            String n = info.getProfile().name();
            if (!n.equals(me)) names.add(n);
        }
        java.util.Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    private void contactRow(Ui u, int y, String name, String sub) {
        u.round(sx + 4, y, sw - 8, 18, 0xFF1C1C1E);
        u.round(sx + 7, y + 3, 12, 12, 0xFF5E5CE6);
        u.center(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(), sx + 13, y + 5, 0xFFFFFFFF);
        u.text(name.length() > 11 ? name.substring(0, 10) + "." : name, sx + 23, y + 2, 0xFFFFFFFF);
        u.text(sub, sx + 23, y + 10, 0xFF8E8E93);
        hits.add(new Hit(sx + 4, y, sw - 8, 18, () -> { chatWith = name; box.setValue(""); go(Page.CHAT); }));
    }

    private void messages(Ui u) {
        header(u, "Messages", null);
        int y = sy + 34, maxY = sy + sh - 14;
        for (String n : Inbox.recentNames()) {
            if (y + 18 > maxY) break;
            var list = Inbox.THREADS.get(n);
            String last = list.get(list.size() - 1).text();
            contactRow(u, y, n, last.length() > 14 ? last.substring(0, 13) + "." : last);
            y += 20;
        }
        if (Inbox.THREADS.isEmpty()) {
            u.text("No messages yet.", sx + 10, y, 0xFF8E8E93);
            u.text("Pick someone in Phone.", sx + 10, y + 10, 0xFF8E8E93);
        }
    }

    private void phone(Ui u) {
        u.text(phoneContactsTab ? "Contacts" : "Recents", sx + 8, sy + 16, 0xFFFFFFFF);
        int half = sw / 2, ty = sy + 28;
        u.text("Recents", sx + 8, ty, phoneContactsTab ? 0xFF8E8E93 : 0xFF0A84FF);
        u.text("Contacts", sx + half + 4, ty, phoneContactsTab ? 0xFF0A84FF : 0xFF8E8E93);
        hits.add(new Hit(sx, ty - 2, half, 12, () -> phoneContactsTab = false));
        hits.add(new Hit(sx + half, ty - 2, half, 12, () -> phoneContactsTab = true));

        int y = ty + 14, maxY = sy + sh - 14;
        List<String> names = phoneContactsTab ? onlineNames() : Inbox.recentNames();
        for (String n : names) {
            if (y + 18 > maxY) break;
            contactRow(u, y, n, phoneContactsTab ? "online" : "tap to message");
            y += 20;
        }
        if (names.isEmpty()) u.text(phoneContactsTab ? "Nobody else online." : "No recent chats.", sx + 10, y, 0xFF8E8E93);
    }

    private void chat(Ui u) {
        header(u, chatWith, Page.MESSAGES);
        box.setX(sx + 4); box.setY(sy + sh - 26); box.setWidth(sw - 8);

        var list = Inbox.THREADS.getOrDefault(chatWith, List.of());
        int maxW = sw - 28, top = sy + 30, y = sy + sh - 32;
        for (int i = list.size() - 1; i >= 0 && y > top; i--) {
            var m = list.get(i);
            List<String> lines = wrap(m.text(), maxW - 8);
            int h = lines.size() * 9 + 4;
            y -= h + 3;
            int bw = 8; for (String l : lines) bw = Math.max(bw, u.width(l) + 8);
            int bx = m.mine() ? sx + sw - 6 - bw : sx + 6;
            u.round(bx, y, bw, h, m.mine() ? 0xFF0A84FF : 0xFF2C2C2E);
            for (int k = 0; k < lines.size(); k++) u.text(lines.get(k), bx + 4, y + 3 + k * 9, 0xFFFFFFFF);
        }
    }

    private List<String> wrap(String text, int maxW) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            while (font.width(word) > maxW) {                         // hard-split very long words
                int cut = word.length();
                while (cut > 1 && font.width(word.substring(0, cut)) > maxW) cut--;
                if (cur.length() > 0) { out.add(cur.toString()); cur.setLength(0); }
                out.add(word.substring(0, cut)); word = word.substring(cut);
            }
            String trial = cur.length() == 0 ? word : cur + " " + word;
            if (font.width(trial) > maxW) { if (cur.length() > 0) out.add(cur.toString()); cur.setLength(0); cur.append(word); }
            else { cur.setLength(0); cur.append(trial); }
        }
        if (cur.length() > 0 || out.isEmpty()) out.add(cur.toString());
        return out;
    }

    // ---- input -------------------------------------------------------------------------------
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit h = hits.get(i);
                if (h.contains(event.x(), event.y())) { h.action().run(); return true; }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (page == Page.CHAT && (key == 257 || key == 335)) {            // Enter / keypad Enter
            Inbox.send(chatWith, box.getValue());
            box.setValue("");
            return true;
        }
        if (key == 256 && page != Page.HOME) {                            // Esc = back toward home
            go(switch (page) { case CHAT -> Page.MESSAGES; case COLORS -> Page.SETTINGS; default -> Page.HOME; });
            return true;
        }
        return super.keyPressed(event);
    }
}
