package bms.player.beatoraja.audio;

import java.nio.file.Path;

public class ShortPCM extends PCM {

	ShortPCM(int channels, int sampleRate, int start, int len, short[] sample) {
        super(channels, sampleRate, start, len);
        this.sample = sample;
	}

	public ShortPCM getSample(int sample) {
        return this;
	}

	// Why no-op: tempo resampling needs a DSP path (TarsosDSP restore open);
	// returning this keeps playback pitch-correct instead of corrupting audio.
	public ShortPCM changeTempo(float rate) {
        return this;
	}

	
	public byte[] getAudioData() {
        short[] data = (sample instanceof short[]) ? (short[]) sample : null;
        if (data == null || data.length == 0) {
            return new byte[0];
        }
        int length = Math.min(data.length, Math.max(0, len) > 0 ? start + len : data.length);
        int from = Math.min(Math.max(0, start), data.length);
        int to = Math.min(Math.max(from, length), data.length);
        byte[] out = new byte[(to - from) * 2];
        for (int i = from, j = 0; i < to; i++, j += 2) {
            short s = data[i];
            out[j] = (byte) (s & 0xFF);
            out[j + 1] = (byte) ((s >>> 8) & 0xFF);
        }
        return out;
	}

	
	public int getAudioFormat() {
		return 0;
	}
}
