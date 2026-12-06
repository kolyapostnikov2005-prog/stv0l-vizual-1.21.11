package com.example;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Lightweight periodic rollback recorder: every configured interval (default 10 minutes),
 * asynchronously captures a 30-second Motion-JPEG AVI clip using non-blocking GPU readback
 * and background low-priority JPEG encoding to preserve FPS.
 */
public final class ReplayRollbackManager {
    private static final DateTimeFormatter FILE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final ExecutorService ENCODE_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "stv0l-replay-encoder");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });

    private static long lastAutoCycleMs = 0L;
    private static volatile boolean recording = false;
    private static long recordStartedMs = 0L;
    private static long recordStopAtMs = 0L;
    private static long nextFrameCaptureMs = 0L;
    private static volatile boolean frameInFlight = false;
    private static volatile long frameInFlightSinceMs = 0L;
    private static final AtomicInteger QUEUED_ENCODE_FRAMES = new AtomicInteger(0);
    private static volatile String statusText = "\u041e\u0436\u0438\u0434\u0430\u043d\u0438\u0435";
    private static volatile AviMjpegSession activeSession = null;

    private ReplayRollbackManager() {
    }

    public static Path getClipsDir() {
        Minecraft mc = Minecraft.getInstance();
        Path base = mc != null && mc.gameDirectory != null ? mc.gameDirectory.toPath() : Path.of(".");
        return base.resolve("stv0l_replays");
    }

    public static boolean isRecording() {
        return recording;
    }

    public static String getStatusLabel() {
        if (recording) {
            long elapsedSec = Math.max(0L, (System.currentTimeMillis() - recordStartedMs) / 1000L);
            return "\u0417\u0430\u043f\u0438\u0441\u044c " + elapsedSec + "/" + StorageClusterMod.replayDurationSeconds + "\u0441";
        }
        if (!StorageClusterMod.replayEnabled) {
            return "\u0412\u044b\u043a\u043b\u044e\u0447\u0435\u043d";
        }
        long intervalMs = Math.max(1L, StorageClusterMod.replayIntervalMinutes) * 60_000L;
        if (lastAutoCycleMs <= 0L) {
            return "\u041e\u0436\u0438\u0434\u0430\u043d\u0438\u0435 (" + StorageClusterMod.replayIntervalMinutes + "\u043c)";
        }
        long leftSec = Math.max(0L, (lastAutoCycleMs + intervalMs - System.currentTimeMillis()) / 1000L);
        return String.format("\u0421\u043b\u0435\u0434. \u0447\u0435\u0440\u0435\u0437 %d:%02d", leftSec / 60L, leftSec % 60L);
    }

    public static void triggerManualClip() {
        if (recording) {
            stopRecording(true);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null) {
            NotificationManager.push("\u041e\u0442\u043a\u0430\u0442", "\u0417\u0430\u0439\u0434\u0438 \u0432 \u043c\u0438\u0440 \u0434\u043b\u044f \u0437\u0430\u043f\u0438\u0441\u0438", false);
            return;
        }
        startRecording(true);
    }

    public static void tick(Minecraft mc) {
        if (mc == null || mc.level == null || mc.player == null || FeatureControlClient.isBlocked("replay")) {
            if (recording) {
                stopRecording(false);
            }
            frameInFlight = false;
            return;
        }
        boolean canCaptureWindow = isCaptureReady(mc);
        long now = System.currentTimeMillis();
        if (!recording) {
            if (!StorageClusterMod.replayEnabled) {
                return;
            }
            if (!canCaptureWindow || mc.isPaused()) {
                // Keep idle/minimized AFK time from triggering immediate capture cycles
                if (lastAutoCycleMs > 0L) {
                    lastAutoCycleMs += 50L;
                }
                return;
            }
            if (lastAutoCycleMs == 0L) {
                lastAutoCycleMs = now;
                return;
            }
            long intervalMs = Math.max(1L, StorageClusterMod.replayIntervalMinutes) * 60_000L;
            if (now - lastAutoCycleMs >= intervalMs) {
                lastAutoCycleMs = now;
                startRecording(false);
            }
            return;
        }

        if (now >= recordStopAtMs) {
            stopRecording(true);
            return;
        }

        if (!canCaptureWindow) {
            return;
        }

        if (frameInFlight && now - frameInFlightSinceMs > 3000L) {
            frameInFlight = false;
        }

        if (!frameInFlight && QUEUED_ENCODE_FRAMES.get() < 4 && now >= nextFrameCaptureMs) {
            int fps = Math.max(8, Math.min(20, StorageClusterMod.replayFps));
            nextFrameCaptureMs = now + (1000L / fps);
            captureAsyncFrame(mc);
        }
    }

    private static boolean isCaptureReady(Minecraft mc) {
        if (!mc.isWindowActive() || mc.getWindow() == null || mc.getOverlay() != null) {
            return false;
        }
        if (mc.getWindow().getWidth() <= 0 || mc.getWindow().getHeight() <= 0) {
            return false;
        }
        RenderTarget target = mc.getMainRenderTarget();
        return target != null && target.width > 0 && target.height > 0 && target.getColorTexture() != null;
    }

    public static void renderHudBadge(GuiGraphics g, Minecraft mc) {
        if (!recording || mc.options.hideGui || FeatureControlClient.isBlocked("replay")) {
            return;
        }
        long elapsed = Math.max(0L, (System.currentTimeMillis() - recordStartedMs) / 1000L);
        String txt = "\u25cf OTKAT " + elapsed + "/" + StorageClusterMod.replayDurationSeconds + "\u0441";
        int w = FontHelper.width(mc.font, txt) + 12;
        int x = g.guiWidth() - w - 10;
        int y = 10;
        GuiShapeUtils.fillRoundedRect(g, x, y, w, 14, 4, 0xCC0F172A);
        GuiShapeUtils.drawRoundedBorder(g, x, y, w, 14, 4, 0xFFEF4444);
        FontHelper.draw(g, mc.font, txt, x + 6, y + 3, 0xFFFCA5A5, false);
    }

    private static void startRecording(boolean manual) {
        int durationSec = Math.max(10, Math.min(60, StorageClusterMod.replayDurationSeconds));
        int fps = Math.max(8, Math.min(20, StorageClusterMod.replayFps));
        long now = System.currentTimeMillis();
        recordStartedMs = now;
        recordStopAtMs = now + durationSec * 1000L;
        nextFrameCaptureMs = now;
        recording = true;
        statusText = "\u0417\u0430\u043f\u0438\u0441\u044c...";

        Path dir = getClipsDir();
        String name = "otkat_" + LocalDateTime.now().format(FILE_TIME_FMT) + ".avi";
        Path file = dir.resolve(name);
        AviMjpegSession session = new AviMjpegSession(file, fps);
        activeSession = session;
        ENCODE_EXECUTOR.execute(() -> {
            try {
                Files.createDirectories(dir);
                trimOldClips(dir, Math.max(2, StorageClusterMod.replayMaxClips - 1));
                session.open();
            } catch (IOException ignored) {
            }
        });
        if (manual) {
            NotificationManager.push("\u041e\u0442\u043a\u0430\u0442 \u0437\u0430\u043f\u0443\u0449\u0435\u043d", "\u0417\u0430\u043f\u0438\u0441\u044c " + durationSec + "\u0441 \u0432 stv0l_replays", false);
        }
    }

    private static void stopRecording(boolean notify) {
        recording = false;
        frameInFlight = false;
        AviMjpegSession closing = activeSession;
        activeSession = null;
        lastAutoCycleMs = System.currentTimeMillis();
        if (closing != null) {
            ENCODE_EXECUTOR.execute(() -> {
                closing.close();
                if (notify) {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc != null) {
                        mc.execute(() -> NotificationManager.push("\u041e\u0442\u043a\u0430\u0442 \u0441\u043e\u0445\u0440\u0430\u043d\u0451\u043d", closing.file.getFileName().toString(), false));
                    }
                }
            });
        }
    }

    private static int chooseSafeDownscale(int width, int height, int requested) {
        int clamped = Math.max(1, Math.min(4, requested));
        for (int d = clamped; d >= 1; d--) {
            if (width % d == 0 && height % d == 0) {
                return d;
            }
        }
        return 1;
    }

    private static void captureAsyncFrame(Minecraft mc) {
        RenderTarget target = mc.getMainRenderTarget();
        if (target == null || target.width <= 0 || target.height <= 0 || target.getColorTexture() == null) {
            return;
        }
        int downscale = chooseSafeDownscale(target.width, target.height, Math.max(2, Math.min(4, StorageClusterMod.replayDownscale)));
        frameInFlight = true;
        frameInFlightSinceMs = System.currentTimeMillis();
        try {
            Screenshot.takeScreenshot(target, downscale, img -> {
                frameInFlight = false;
                AviMjpegSession session = activeSession;
                if (session == null || !recording || img == null) {
                    if (img != null) {
                        img.close();
                    }
                    return;
                }
                if (QUEUED_ENCODE_FRAMES.get() >= 4) {
                    img.close();
                    return;
                }
                int w = img.getWidth();
                int h = img.getHeight();
                int[] pixels;
                try {
                    pixels = img.getPixels();
                } catch (Throwable ignored) {
                    return;
                } finally {
                    img.close();
                }
                if (w <= 0 || h <= 0 || pixels == null) {
                    return;
                }
                QUEUED_ENCODE_FRAMES.incrementAndGet();
                ENCODE_EXECUTOR.execute(() -> {
                    try {
                        session.writeFrame(w, h, pixels);
                    } finally {
                        QUEUED_ENCODE_FRAMES.decrementAndGet();
                    }
                });
            });
        } catch (Throwable t) {
            frameInFlight = false;
        }
    }

    private static void trimOldClips(Path dir, int keepMax) {
        try {
            List<Path> clips = new ArrayList<>();
            try (var stream = Files.list(dir)) {
                stream.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(".avi"))
                        .forEach(clips::add);
            }
            if (clips.size() <= keepMax) {
                return;
            }
            clips.sort(Comparator.comparingLong(p -> {
                try {
                    return Files.getLastModifiedTime(p).toMillis();
                } catch (IOException e) {
                    return 0L;
                }
            }));
            for (int i = 0; i < clips.size() - keepMax; i++) {
                Files.deleteIfExists(clips.get(i));
            }
        } catch (IOException ignored) {
        }
    }

    /**
     * Minimal zero-dependency Motion-JPEG RIFF AVI writer.
     */
    private static final class AviMjpegSession {
        final Path file;
        final int fps;
        private RandomAccessFile raf;
        private int width = 0;
        private int height = 0;
        private int frameCount = 0;
        private long moviListStart = 0L;
        private final List<Integer> chunkOffsets = new ArrayList<>();
        private final List<Integer> chunkSizes = new ArrayList<>();
        private BufferedImage reusableImg;
        private ImageWriter jpegWriter;
        private ImageWriteParam jpegParam;

        AviMjpegSession(Path file, int fps) {
            this.file = file;
            this.fps = fps;
        }

        synchronized void open() throws IOException {
            raf = new RandomAccessFile(file.toFile(), "rw");
            raf.setLength(0L);
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
            if (writers.hasNext()) {
                jpegWriter = writers.next();
                jpegParam = jpegWriter.getDefaultWriteParam();
                if (jpegParam.canWriteCompressed()) {
                    jpegParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                    jpegParam.setCompressionQuality(0.76f);
                }
            }
        }

        synchronized void writeFrame(int w, int h, int[] argb) {
            if (raf == null || jpegWriter == null || w <= 0 || h <= 0 || argb == null) {
                return;
            }
            try {
                if (width == 0) {
                    width = w;
                    height = h;
                    writeHeaders(w, h);
                    reusableImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
                }
                if (w != width || h != height || argb.length < w * h) {
                    return;
                }
                reusableImg.setRGB(0, 0, w, h, argb, 0, w);
                ByteArrayOutputStream baos = new ByteArrayOutputStream(32768);
                try (MemoryCacheImageOutputStream mcios = new MemoryCacheImageOutputStream(baos)) {
                    jpegWriter.setOutput(mcios);
                    jpegWriter.write(null, new IIOImage(reusableImg, null, null), jpegParam);
                }
                byte[] jpg = baos.toByteArray();
                long pos = raf.getFilePointer();
                int offsetFromMovi = (int) (pos - (moviListStart + 8L));
                writeTag("00dc");
                writeIntLE(jpg.length);
                raf.write(jpg);
                if ((jpg.length & 1) != 0) {
                    raf.write(0);
                }
                chunkOffsets.add(offsetFromMovi);
                chunkSizes.add(jpg.length);
                frameCount++;
            } catch (Throwable ignored) {
            }
        }

        synchronized void close() {
            if (raf == null) {
                return;
            }
            try {
                if (width > 0 && frameCount > 0) {
                    long moviEnd = raf.getFilePointer();
                    int moviSize = (int) (moviEnd - (moviListStart + 8L));
                    // Write idx1 index
                    writeTag("idx1");
                    writeIntLE(chunkOffsets.size() * 16);
                    for (int i = 0; i < chunkOffsets.size(); i++) {
                        writeTag("00dc");
                        writeIntLE(0x10); // AVIIF_KEYFRAME
                        writeIntLE(chunkOffsets.get(i));
                        writeIntLE(chunkSizes.get(i));
                    }
                    long totalSize = raf.getFilePointer();
                    // Patch RIFF size, avih totalFrames, strh length, movi size
                    raf.seek(4L);
                    writeIntLE((int) (totalSize - 8L));
                    raf.seek(48L); // avih dwTotalFrames
                    writeIntLE(frameCount);
                    raf.seek(140L); // strh dwLength
                    writeIntLE(frameCount);
                    raf.seek(moviListStart + 4L);
                    writeIntLE(moviSize);
                }
            } catch (IOException ignored) {
            } finally {
                try {
                    raf.close();
                } catch (IOException ignored) {
                }
                if (jpegWriter != null) {
                    jpegWriter.dispose();
                }
                raf = null;
            }
        }

        private void writeHeaders(int w, int h) throws IOException {
            int microSecPerFrame = 1_000_000 / Math.max(1, fps);
            writeTag("RIFF");
            writeIntLE(0); // patched on close
            writeTag("AVI ");

            writeTag("LIST");
            writeIntLE(192);
            writeTag("hdrl");

            // avih (56 bytes) -> starts at offset 24, data at 32, dwTotalFrames at 48
            writeTag("avih");
            writeIntLE(56);
            writeIntLE(microSecPerFrame);
            writeIntLE(w * h * 3);
            writeIntLE(0);
            writeIntLE(0x10); // AVIF_HASINDEX
            writeIntLE(0); // offset 48: total frames
            writeIntLE(0);
            writeIntLE(1);
            writeIntLE(w * h * 3);
            writeIntLE(w);
            writeIntLE(h);
            writeIntLE(0);
            writeIntLE(0);
            writeIntLE(0);
            writeIntLE(0);

            // strl LIST (116 bytes)
            writeTag("LIST");
            writeIntLE(116);
            writeTag("strl");

            // strh (56 bytes) -> dwLength at offset 140
            writeTag("strh");
            writeIntLE(56);
            writeTag("vids");
            writeTag("MJPG");
            writeIntLE(0);
            writeIntLE(0);
            writeIntLE(0);
            writeIntLE(1);
            writeIntLE(fps);
            writeIntLE(0);
            writeIntLE(0); // offset 140: dwLength
            writeIntLE(w * h * 3);
            writeIntLE(-1);
            writeIntLE(0);
            writeShortLE((short) 0);
            writeShortLE((short) 0);
            writeShortLE((short) w);
            writeShortLE((short) h);

            // strf BITMAPINFOHEADER (40 bytes)
            writeTag("strf");
            writeIntLE(40);
            writeIntLE(40);
            writeIntLE(w);
            writeIntLE(h);
            writeShortLE((short) 1);
            writeShortLE((short) 24);
            writeTag("MJPG");
            writeIntLE(w * h * 3);
            writeIntLE(0);
            writeIntLE(0);
            writeIntLE(0);
            writeIntLE(0);

            // movi LIST
            moviListStart = raf.getFilePointer();
            writeTag("LIST");
            writeIntLE(0); // patched on close
            writeTag("movi");
        }

        private void writeTag(String s) throws IOException {
            raf.write(s.getBytes(StandardCharsets.US_ASCII), 0, 4);
        }

        private void writeIntLE(int v) throws IOException {
            raf.write(v & 0xFF);
            raf.write((v >>> 8) & 0xFF);
            raf.write((v >>> 16) & 0xFF);
            raf.write((v >>> 24) & 0xFF);
        }

        private void writeShortLE(short v) throws IOException {
            raf.write(v & 0xFF);
            raf.write((v >>> 8) & 0xFF);
        }
    }
}
