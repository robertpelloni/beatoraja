package bms.player.beatoraja.audio;

import be.tarsos.dsp.AudioDispatcher;
import be.tarsos.dsp.AudioEvent;
import be.tarsos.dsp.AudioProcessor;
import be.tarsos.dsp.io.jvm.AudioDispatcherFactory;
import be.tarsos.dsp.WaveformSimilarityBasedOverlapAdd;
import be.tarsos.dsp.WaveformSimilarityBasedOverlapAdd.Parameters;

import java.util.ArrayList;
import java.util.List;

/**
 * TarsosDSP WSOLA を使ったオフラインの PCM タイムストレッチ処理。
 *
 * @author souki202
 */
public final class TimeStretchProcessor {

	private TimeStretchProcessor() {}

	public static PCM stretch(PCM pcm, float rate) {
		if (pcm == null || rate <= 0f || rate == 1f) {
			return pcm;
		}
		final float[] samples = toFloatArray(pcm);
		if (samples.length == 0) {
			return pcm;
		}

		WaveformSimilarityBasedOverlapAdd wsola = new WaveformSimilarityBasedOverlapAdd(
				Parameters.musicDefaults(rate, pcm.sampleRate));
		AudioDispatcher dispatcher;
		try {
			dispatcher = AudioDispatcherFactory.fromFloatArray(
					samples, pcm.sampleRate, wsola.getInputBufferSize(), wsola.getOverlap());
		} catch (Exception e) {
			return pcm; // dispatcher生成不可時はフォールバック
		}
		dispatcher.addAudioProcessor(wsola);

		List<Float> out = new ArrayList<>((int) (samples.length / rate) + 1024);
		AudioProcessor collector = new AudioProcessor() {
			@Override
			public boolean process(AudioEvent audioEvent) {
				float[] buffer = audioEvent.getFloatBuffer();
				for (float v : buffer) {
					out.add(v);
				}
				return true;
			}

			@Override
			public void processingFinished() {
			}
		};
		dispatcher.addAudioProcessor(collector);
		dispatcher.run();

		float[] stretched = new float[out.size()];
		for (int i = 0; i < out.size(); i++) {
			stretched[i] = out.get(i);
		}

		return toPCM(pcm, stretched);
	}

	private static float[] toFloatArray(PCM pcm) {
		// Why: 以前は未定義変数 s/sample() 参照と f.sample 誤参照で赤ビルド。
		// FloatPCM 実データは samples/start/len、BytePCM は byte[] スライスを変換。
		// ShortPCM/ShortDirectPCM はスタブのため安全に空へフォールバックし、
		// stretch() 側の早期 return で無変換となる。
		if (pcm instanceof FloatPCM f) {
			if (f.samples == null || f.len <= 0) {
				return new float[0];
			}
			final int len = Math.min(f.len, Math.max(f.samples.length - f.start, 0));
			if (len <= 0) {
				return new float[0];
			}
			float[] out = new float[len];
			System.arraycopy(f.samples, Math.max(f.start, 0), out, 0, len);
			return out;
		} else if (pcm instanceof ShortPCM) {
			// ShortPCM は現状スタブ。変換せず空を返し、呼び出し側で無変換フォールバック。
			return new float[0];
		} else if (pcm instanceof ShortDirectPCM) {
			return new float[0];
		} else if (pcm instanceof BytePCM b) {
			// Why: BytePCM carries signed 8-bit samples, so convert the
			// start/len slice to float instead of silently no-opping the
			// stretch. No live producer exists in-tree (verified by search),
			// so enabling this path is latent-safe.
			if (!(b.sample instanceof byte[]) || b.len <= 0) {
				return new float[0];
			}
			final byte[] data = (byte[]) b.sample;
			final int from = Math.max(b.start, 0);
			final int len = Math.min(b.len, Math.max(data.length - from, 0));
			if (len <= 0) {
				return new float[0];
			}
			float[] out = new float[len];
			for (int i = 0; i < len; i++) {
				out[i] = data[from + i] / 128.0f;
			}
			return out;
		}
		return new float[0];
	}

	private static PCM toPCM(PCM src, float[] stretched) {
		// チャンネル数とサンプルレートを維持し、クリッピング回避のため FloatPCM で保持する。
		int channels = src.channels;
		int len = (stretched.length / channels) * channels;
		float[] data = new float[len];
		System.arraycopy(stretched, 0, data, 0, len);
		return new FloatPCM(channels, src.sampleRate, 0, len, data);
	}
}