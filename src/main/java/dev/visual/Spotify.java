package dev.visual;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Windows only: media keys for control, the Spotify window title for the song name. */
public final class Spotify {
    public static final int NEXT = 0xB0, PREVIOUS = 0xB1, PLAY_PAUSE = 0xB3, VOL_DOWN = 0xAE, VOL_UP = 0xAF;
    private static final boolean WINDOWS = System.getProperty("os.name").toLowerCase().contains("win");
    private static volatile String song = "";

    private interface Keys extends StdCallLibrary {
        void keybd_event(byte vk, byte scan, int flags, Pointer extra);
    }

    public static String song() { return song; }

    public static void press(int key) {
        if (!WINDOWS) return;
        Keys keys = Native.load("user32", Keys.class);
        keys.keybd_event((byte) key, (byte) 0, 1, null);
        keys.keybd_event((byte) key, (byte) 0, 3, null);
    }

    public static void start() {
        if (!WINDOWS) return;
        Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "donutvisual-spotify");
            t.setDaemon(true);
            return t;
        }).scheduleWithFixedDelay(Spotify::poll, 1, 2, TimeUnit.SECONDS);
    }

    private static void poll() {
        try {
            String[] found = {""};
            User32.INSTANCE.EnumWindows((hwnd, data) -> {
                if (!User32.INSTANCE.IsWindowVisible(hwnd)) return true;
                char[] buffer = new char[256];
                User32.INSTANCE.GetWindowText(hwnd, buffer, buffer.length);
                String title = Native.toString(buffer);
                if (title.isEmpty()) return true;
                IntByReference pid = new IntByReference();
                User32.INSTANCE.GetWindowThreadProcessId(hwnd, pid);
                boolean spotify = ProcessHandle.of(pid.getValue())
                        .flatMap(p -> p.info().command())
                        .map(c -> c.toLowerCase().endsWith("spotify.exe"))
                        .orElse(false);
                if (!spotify) return true;
                found[0] = title.startsWith("Spotify") ? "Paused" : title;
                return false;
            }, null);
            song = found[0];
        } catch (Throwable e) {
            song = "";
        }
    }
}
