package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.nio.ByteBuffer;

final class MusicPlayback implements Runnable, AudioManager.OnAudioFocusChangeListener {
    interface Listener {
        void ended(MusicPlayback source, String reason);
    }

    private final Context context;
    private final Uri file;
    private final Listener listener;
    private final AudioManager manager;
    private final AudioAttributes attributes = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
    private final AudioFocusRequest focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attributes).setOnAudioFocusChangeListener(this).setWillPauseWhenDucked(true).build();
    private volatile boolean stopped;
    private volatile MusicLevels levels;
    private AudioTrack track;
    private int rate, channels;
    private long frames;

    MusicPlayback(Context context, Uri file, Listener listener) {
        this.context = context.getApplicationContext();
        this.file = file;
        this.listener = listener;
        manager = context.getSystemService(AudioManager.class);
    }

    boolean start() {
        if (manager == null || manager.requestAudioFocus(focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return false;
        new Thread(this, "visualizer-player").start();
        return true;
    }

    void stop() {
        if (stopped) return;
        stopped = true;
        manager.abandonAudioFocusRequest(focus);
    }

    @Override public void onAudioFocusChange(int change) {
        if (change < 0) listener.ended(this, "Stopped for other audio");
    }

    long display(float[] left, float[] right) {
        MusicLevels current = levels;
        return current == null ? -1 : current.copy(left, right) / rate;
    }

    @Override public void run() {
        MediaExtractor source = new MediaExtractor();
        String result = "Finished";
        try {
            source.setDataSource(context, file, null);
            if (source.getTrackCount() != 1) throw new IllegalArgumentException();
            MediaFormat format = source.getTrackFormat(0);
            String mime = format.getString(MediaFormat.KEY_MIME);
            if (mime == null || !mime.startsWith("audio/")) throw new IllegalArgumentException();
            source.selectTrack(0);
            if ("audio/raw".equals(mime)) raw(source, format);
            else decode(source, format, mime);
            if (!stopped && frames == 0) throw new IllegalArgumentException();
            long deadline = SystemClock.elapsedRealtime() + 3000;
            while (!stopped && Integer.toUnsignedLong(track.getPlaybackHeadPosition()) < frames
                    && SystemClock.elapsedRealtime() < deadline) SystemClock.sleep(15);
        } catch (Exception invalid) {
            result = "Cannot play this file. Choose accessible, unprotected mono or stereo audio.";
        } finally {
            source.release();
            if (track != null) track.release();
            final String message = result;
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override public void run() { listener.ended(MusicPlayback.this, message); }
            });
        }
    }

    private void raw(MediaExtractor source, MediaFormat format) {
        ByteBuffer data = ByteBuffer.allocateDirect(256 * 1024);
        while (!stopped) {
            data.clear();
            int size = source.readSampleData(data, 0);
            if (size < 0) return;
            data.position(0).limit(size);
            write(format, data);
            if (!source.advance()) return;
        }
    }

    private void decode(MediaExtractor source, MediaFormat format, String mime) throws Exception {
        MediaCodec decoder = MediaCodec.createDecoderByType(mime);
        try {
            decoder.configure(format, null, null, 0);
            decoder.start();
            boolean sentEnd = false;
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            long progress = SystemClock.elapsedRealtime();
            while (!stopped) {
                if (!sentEnd) {
                    int input = decoder.dequeueInputBuffer(10000);
                    if (input >= 0) {
                        int size = source.readSampleData(decoder.getInputBuffer(input), 0);
                        if (size < 0) {
                            decoder.queueInputBuffer(input, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            sentEnd = true;
                        } else {
                            if ((source.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_ENCRYPTED) != 0)
                                throw new IllegalArgumentException();
                            decoder.queueInputBuffer(input, 0, size, source.getSampleTime(), 0);
                            source.advance();
                        }
                    }
                }
                int output = decoder.dequeueOutputBuffer(info, 10000);
                if (output >= 0) {
                    if (info.size > 0 && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        ByteBuffer data = decoder.getOutputBuffer(output);
                        data.position(info.offset).limit(info.offset + info.size);
                        write(decoder.getOutputFormat(output), data);
                        progress = SystemClock.elapsedRealtime();
                    }
                    decoder.releaseOutputBuffer(output, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return;
                }
                if (SystemClock.elapsedRealtime() - progress > 10000) throw new IllegalStateException();
            }
        } finally {
            decoder.release();
        }
    }

    private void write(MediaFormat format, ByteBuffer data) {
        if (stopped || !data.hasRemaining()) return;
        int hz = format.getInteger(MediaFormat.KEY_SAMPLE_RATE);
        int count = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
        if (format.containsKey(MediaFormat.KEY_PCM_ENCODING)
                && format.getInteger(MediaFormat.KEY_PCM_ENCODING) != AudioFormat.ENCODING_PCM_16BIT)
            throw new IllegalArgumentException();
        if (track == null) {
            rate = hz;
            channels = count;
            levels = new MusicLevels(rate, channels);
            int mask = count == 1 ? AudioFormat.CHANNEL_OUT_MONO : AudioFormat.CHANNEL_OUT_STEREO;
            int size = AudioTrack.getMinBufferSize(hz, mask, AudioFormat.ENCODING_PCM_16BIT);
            if (size <= 0) throw new IllegalArgumentException();
            AudioFormat pcm = new AudioFormat.Builder().setChannelMask(mask).setSampleRate(hz)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT).build();
            track = new AudioTrack.Builder().setAudioAttributes(attributes).setAudioFormat(pcm)
                    .setBufferSizeInBytes(size).setTransferMode(AudioTrack.MODE_STREAM).build();
            track.play();
        }
        if (rate != hz || channels != count) throw new IllegalArgumentException();
        while (!stopped && data.hasRemaining()) {
            int length = Math.min(data.remaining(), Math.max(1, hz / 40) * count * 2);
            ByteBuffer part = data.duplicate();
            int written = track.write(data, length, AudioTrack.WRITE_BLOCKING);
            if (written <= 0) throw new IllegalStateException();
            part.limit(part.position() + written);
            levels.accept(part);
            frames += written / (count * 2);
        }
    }
}
