package com.example.celular.client;

import com.example.celular.CelularMod;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pantalla del celular (estilo iPhone, todo dibujado con código e iconos propios).
 * Fase 1: pantalla de inicio + app Contactos. Las demás apps muestran "Próximamente".
 */
public class PhoneScreen extends Screen {

    private enum Page { HOME, CONTACTS, ADD, SOON }

    private record App(String id, String label, String icon) {
    }

    // tamaño del celular (en unidades de GUI antes de escalar)
    private static final int PW = 120;
    private static final int PH = 232;
    // pantalla interior
    private static final int SX = 4;
    private static final int SY = 4;
    private static final int SW = PW - 8;
    private static final int SH = PH - 8;

    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFF8E8E93;
    private static final int BLUE = 0xFF007AFF;
    private static final int RED = 0xFFFF3B30;
    private static final int APP_BG = 0xFFF2F2F7;
    private static final int[] AVATARS = {0xFFFF9500, 0xFF34C759, 0xFF5856D6, 0xFFFF2D55,
            0xFF007AFF, 0xFFAF52DE, 0xFF5AC8FA, 0xFFFF6B35};

    private static final App[] GRID = {
            new App("camera", "Cámara", "camera"),
            new App("photos", "Fotos", "photos"),
            new App("music", "Música", "music"),
            new App("settings", "Ajustes", "settings")
    };
    private static final App[] DOCK = {
            new App("phone", "Teléfono", "phone"),
            new App("contacts", "Contactos", "contacts")
    };

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final Map<String, ResourceLocation> TEX = new HashMap<>();

    private static ResourceLocation tex(String icon) {
        return TEX.computeIfAbsent(icon, k -> CelularMod.id("textures/gui/icons/" + k + ".png"));
    }

    // ----- estado -----
    private Page page = Page.HOME;
    private App soonApp = null;
    private final List<ContactStore.Contact> contacts = ContactStore.load();
    private int scroll = 0;
    private String fUser = "";
    private String fName = "";
    private String error = "";
    private int focus = 0;
    private String toast = "";
    private long toastUntil = 0L;

    private float s = 1F;
    private int ox = 0;
    private int oy = 0;

    // lista de contactos
    private static final int LIST_TOP = 46;
    private static final int LIST_BOTTOM = PH - 22;
    private static final int ROW_H = 24;
    private static final int ROWS_VISIBLE = (LIST_BOTTOM - LIST_TOP) / ROW_H;

    public PhoneScreen() {
        super(Component.literal("Celular"));
    }

    @Override
    protected void init() {
        this.s = Mth.clamp((this.height - 24) / (float) PH, 0.7F, 2.2F);
        this.ox = Math.round((this.width - PW * s) / 2F);
        this.oy = Math.round((this.height - PH * s) / 2F);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private double lx(double mx) {
        return (mx - ox) / s;
    }

    private double ly(double my) {
        return (my - oy) / s;
    }

    // ==================================================================================
    // DIBUJO
    // ==================================================================================

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0xA0000000);

        PoseStack p = g.pose();
        p.pushPose();
        p.translate((float) ox, (float) oy, 0F);
        p.scale(s, s, 1F);
        drawPhone(g);
        p.popPose();
    }

    private void drawPhone(GuiGraphics g) {
        UiUtil.roundRect(g, 0, 0, PW, PH, 16, 0xFF2A2A2E);
        UiUtil.roundRect(g, 1, 1, PW - 2, PH - 2, 15, 0xFF050506);

        boolean home = page == Page.HOME;
        switch (page) {
            case HOME -> drawHome(g);
            case CONTACTS -> drawContacts(g);
            case ADD -> drawAdd(g);
            case SOON -> drawSoon(g);
        }

        drawStatusBar(g, home);

        // indicador de inicio (barra inferior)
        UiUtil.roundRect(g, PW / 2 - 18, PH - 11, 36, 3, 1, home ? 0xE0FFFFFF : 0xFF111114);

        // aviso breve
        if (System.currentTimeMillis() < toastUntil) {
            int w = (int) (font.width(toast) * 0.7F) + 14;
            UiUtil.roundRect(g, (PW - w) / 2, PH - 38, w, 14, 7, 0xE0222226);
            textC(g, toast, PW / 2F, PH - 34, WHITE, 0.7F, false);
        }
    }

    private void drawStatusBar(GuiGraphics g, boolean light) {
        int col = light ? WHITE : BLACK;
        text(g, LocalTime.now().format(TIME), 14, 9, col, 0.8F, true);

        // notch
        UiUtil.roundRect(g, PW / 2 - 14, 7, 28, 9, 4, BLACK);

        // señal
        int bx = PW - 44;
        for (int i = 0; i < 4; i++) {
            int h = 2 + i;
            g.fill(bx + i * 3, 16 - h, bx + i * 3 + 2, 16, col);
        }
        // batería
        int px = PW - 28;
        g.fill(px, 10, px + 13, 16, col);
        g.fill(px + 13, 12, px + 14, 14, col);
    }

    private void drawIcon(GuiGraphics g, String icon, int x, int y, int size) {
        RenderSystem.enableBlend();
        g.blit(tex(icon), x, y, size, size, 0F, 0F, 64, 64, 64, 64);
    }

    // ----- inicio -----
    private int gridX(int col) {
        return 7 + col * 28;
    }

    private int gridY(int row) {
        return 36 + row * 40;
    }

    private int dockX(int i) {
        int total = DOCK.length * 25;
        return 10 + (PW - 20 - total) / 2 + i * 25 + 1;
    }

    private int dockY() {
        return PH - 50;
    }

    private void drawHome(GuiGraphics g) {
        UiUtil.roundGradient(g, SX, SY, SW, SH, 12, 0xFF4A90F5, 0xFF9A5BE8);

        for (int i = 0; i < GRID.length; i++) {
            int x = gridX(i % 4);
            int y = gridY(i / 4);
            drawIcon(g, GRID[i].icon(), x, y, 22);
            textC(g, GRID[i].label(), x + 11, y + 25, WHITE, 0.55F, false);
        }

        // dock
        UiUtil.roundRect(g, 10, dockY() - 5, PW - 20, 33, 11, 0x50FFFFFF);
        for (int i = 0; i < DOCK.length; i++) {
            drawIcon(g, DOCK[i].icon(), dockX(i), dockY(), 22);
        }
    }

    // ----- contactos -----
    private void drawContacts(GuiGraphics g) {
        UiUtil.roundRect(g, SX, SY, SW, SH, 12, APP_BG);

        text(g, "Contactos", 12, 24, BLACK, 1.25F, true);

        // botón +
        int cx = PW - 20;
        int cy = 29;
        UiUtil.circle(g, cx, cy, 7, BLUE);
        g.fill(cx - 3, cy, cx + 4, cy + 1, WHITE);
        g.fill(cx, cy - 3, cx + 1, cy + 4, WHITE);

        if (contacts.isEmpty()) {
            textC(g, "Sin contactos", PW / 2F, 100, GRAY, 0.9F, false);
            textC(g, "Pulsa + para añadir uno", PW / 2F, 114, GRAY, 0.65F, false);
            return;
        }

        int end = Math.min(contacts.size(), scroll + ROWS_VISIBLE);
        for (int i = scroll; i < end; i++) {
            ContactStore.Contact c = contacts.get(i);
            int y = LIST_TOP + (i - scroll) * ROW_H;

            g.fill(12, y + ROW_H - 1, PW - 12, y + ROW_H, 0xFFD8D8DC);

            int color = AVATARS[Math.abs(c.name.toLowerCase(Locale.ROOT).hashCode()) % AVATARS.length];
            UiUtil.circle(g, 20, y + 12, 8, color);
            String initial = c.name.isEmpty() ? "?" : c.name.substring(0, 1).toUpperCase(Locale.ROOT);
            textC(g, initial, 20, y + 8, WHITE, 0.9F, true);

            text(g, shorten(c.name, 12), 32, y + 5, BLACK, 0.85F, false);
            text(g, "@" + shorten(c.user, 16), 32, y + 15, GRAY, 0.62F, false);

            drawIcon(g, "phone", PW - 40, y + 6, 12);
            UiUtil.circle(g, PW - 17, y + 12, 5, RED);
            g.fill(PW - 20, y + 12, PW - 13, y + 13, WHITE);
        }

        if (contacts.size() > ROWS_VISIBLE) {
            textC(g, "Usa la rueda del ratón para ver más", PW / 2F, PH - 21, GRAY, 0.5F, false);
        }
    }

    private String shorten(String str, int max) {
        return str.length() <= max ? str : str.substring(0, max - 1) + "…";
    }

    // ----- añadir contacto -----
    private void drawAdd(GuiGraphics g) {
        UiUtil.roundRect(g, SX, SY, SW, SH, 12, APP_BG);

        text(g, "Cancelar", 12, 22, BLUE, 0.8F, false);
        String save = "Guardar";
        text(g, save, PW - 12 - font.width(save) * 0.8F, 22, BLUE, 0.8F, true);

        text(g, "Nuevo contacto", 12, 38, BLACK, 1.05F, true);

        text(g, "USUARIO DEL MUNDO", 12, 58, GRAY, 0.55F, false);
        drawField(g, 67, focus == 0, fUser.isEmpty() ? "@nombre_en_el_mundo" : "@" + fUser, fUser.isEmpty());

        text(g, "NOMBRE DEL CONTACTO", 12, 96, GRAY, 0.55F, false);
        drawField(g, 105, focus == 1, fName.isEmpty() ? "Cómo quieres verlo" : fName, fName.isEmpty());

        if (!error.isEmpty()) {
            text(g, error, 12, 134, RED, 0.6F, false);
        }

        text(g, "Escribe el nombre exacto del jugador", 12, 150, GRAY, 0.55F, false);
        text(g, "tal como sale en el mundo o servidor.", 12, 158, GRAY, 0.55F, false);
    }

    private void drawField(GuiGraphics g, int y, boolean focused, String shown, boolean placeholder) {
        if (focused) {
            UiUtil.roundRect(g, 9, y - 1, PW - 18, 22, 7, BLUE);
        }
        UiUtil.roundRect(g, 10, y, PW - 20, 20, 6, WHITE);

        String t = shown;
        if (focused && !placeholder && (System.currentTimeMillis() / 500L) % 2L == 0L) {
            t = t + "|";
        }
        text(g, t, 15, y + 6, placeholder ? 0xFFB0B0B6 : BLACK, 0.85F, false);
    }

    // ----- próximamente -----
    private void drawSoon(GuiGraphics g) {
        UiUtil.roundRect(g, SX, SY, SW, SH, 12, APP_BG);
        if (soonApp != null) {
            drawIcon(g, soonApp.icon(), PW / 2 - 22, 68, 44);
            textC(g, soonApp.label(), PW / 2F, 122, BLACK, 1.1F, true);
        }
        textC(g, "Próximamente", PW / 2F, 138, GRAY, 0.8F, false);
        textC(g, "Esta app llega en una fase siguiente", PW / 2F, 152, GRAY, 0.55F, false);
    }

    // ----- texto -----
    private void text(GuiGraphics g, String str, float x, float y, int color, float sc, boolean bold) {
        PoseStack p = g.pose();
        p.pushPose();
        p.translate(x, y, 0F);
        p.scale(sc, sc, 1F);
        if (bold) {
            g.drawString(font, Component.literal(str).withStyle(ChatFormatting.BOLD), 0, 0, color, false);
        } else {
            g.drawString(font, str, 0, 0, color, false);
        }
        p.popPose();
    }

    private void textC(GuiGraphics g, String str, float cx, float y, int color, float sc, boolean bold) {
        float w = (bold ? font.width(Component.literal(str).withStyle(ChatFormatting.BOLD)) : font.width(str)) * sc;
        text(g, str, cx - w / 2F, y, color, sc, bold);
    }

    // ==================================================================================
    // ENTRADA
    // ==================================================================================

    private boolean in(double x, double y, int rx, int ry, int rw, int rh) {
        return x >= rx && x <= rx + rw && y >= ry && y <= ry + rh;
    }

    private void showToast(String msg) {
        this.toast = msg;
        this.toastUntil = System.currentTimeMillis() + 2200L;
    }

    private void openApp(App app) {
        if (app.id().equals("contacts")) {
            page = Page.CONTACTS;
            scroll = 0;
        } else {
            soonApp = app;
            page = Page.SOON;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double x = lx(mouseX);
        double y = ly(mouseY);

        // barra de inicio -> volver al inicio
        if (page != Page.HOME && in(x, y, 24, PH - 20, 72, 16)) {
            page = Page.HOME;
            return true;
        }

        switch (page) {
            case HOME -> {
                for (int i = 0; i < GRID.length; i++) {
                    if (in(x, y, gridX(i % 4), gridY(i / 4), 22, 22)) {
                        openApp(GRID[i]);
                        return true;
                    }
                }
                for (int i = 0; i < DOCK.length; i++) {
                    if (in(x, y, dockX(i), dockY(), 22, 22)) {
                        openApp(DOCK[i]);
                        return true;
                    }
                }
            }
            case CONTACTS -> {
                if (in(x, y, PW - 28, 21, 16, 16)) {
                    fUser = "";
                    fName = "";
                    error = "";
                    focus = 0;
                    page = Page.ADD;
                    return true;
                }
                int end = Math.min(contacts.size(), scroll + ROWS_VISIBLE);
                for (int i = scroll; i < end; i++) {
                    int ry = LIST_TOP + (i - scroll) * ROW_H;
                    if (in(x, y, PW - 42, ry + 4, 16, 16)) {
                        showToast("Las llamadas llegan en la fase 2");
                        return true;
                    }
                    if (in(x, y, PW - 24, ry + 5, 14, 14)) {
                        contacts.remove(i);
                        ContactStore.save(contacts);
                        scroll = Mth.clamp(scroll, 0, Math.max(0, contacts.size() - ROWS_VISIBLE));
                        showToast("Contacto eliminado");
                        return true;
                    }
                }
            }
            case ADD -> {
                if (in(x, y, 8, 16, 46, 14)) {
                    page = Page.CONTACTS;
                    return true;
                }
                if (in(x, y, PW - 56, 16, 48, 14)) {
                    saveContact();
                    return true;
                }
                if (in(x, y, 10, 67, PW - 20, 20)) {
                    focus = 0;
                    return true;
                }
                if (in(x, y, 10, 105, PW - 20, 20)) {
                    focus = 1;
                    return true;
                }
            }
            case SOON -> {
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (page == Page.CONTACTS && contacts.size() > ROWS_VISIBLE) {
            scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, contacts.size() - ROWS_VISIBLE);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        if (page == Page.ADD) {
            appendChar(c);
            return true;
        }
        return super.charTyped(c, modifiers);
    }

    private void appendChar(char c) {
        error = "";
        if (focus == 0) {
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_';
            if (ok && fUser.length() < 16) fUser += c;
        } else {
            if (SharedConstants.isAllowedChatCharacter(c) && fName.length() < 20) fName += c;
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (page == Page.ADD) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                page = Page.CONTACTS;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                if (focus == 0 && !fUser.isEmpty()) fUser = fUser.substring(0, fUser.length() - 1);
                if (focus == 1 && !fName.isEmpty()) fName = fName.substring(0, fName.length() - 1);
                error = "";
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_TAB) {
                focus = 1 - focus;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                if (focus == 0) focus = 1;
                else saveContact();
                return true;
            }
            if (Screen.isPaste(keyCode) && this.minecraft != null) {
                String clip = this.minecraft.keyboardHandler.getClipboard();
                for (char c : clip.toCharArray()) {
                    if (c != '\n' && c != '\r') appendChar(c);
                }
                return true;
            }
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_ESCAPE && page != Page.HOME) {
            page = Page.HOME;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void saveContact() {
        String u = fUser.trim();
        String n = fName.trim();
        if (u.length() < 3) {
            error = "El usuario debe tener 3 letras o más.";
            return;
        }
        for (ContactStore.Contact c : contacts) {
            if (c.user.equalsIgnoreCase(u)) {
                error = "Ese usuario ya está en tus contactos.";
                return;
            }
        }
        if (n.isEmpty()) n = u;

        contacts.add(new ContactStore.Contact(u, n));
        contacts.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
        ContactStore.save(contacts);
        page = Page.CONTACTS;
        scroll = 0;
        showToast("Contacto añadido");
    }
}
