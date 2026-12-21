package bms.player.beatoraja.audio;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Headless regression tests for the PCM hierarchy (no LibGDX runtime needed).
 * Locks in the 5.238.1 red-to-green fixes: base-class short[] casts and
 * BytePCM resample/channel/trim math.
 */
public class AudioPCMTest {

	@Test
	public void pcmGetSampleReturnsShortArray() {
		PCM pcm = new PCM();
		short[] data = new short[] { 1, 2, 3, 4 };
		pcm.sample = data;
		assertSame(data, pcm.getSample());
	}

	@Test
	public void shortPcmGetSampleReturnsShortArray() {
		short[] data = new short[8];
		ShortPCM pcm = new ShortPCM(2, 44100, 0, 8, data);
		assertSame(data, pcm.getSample());
	}

	@Test
	public void bytePcmChangeSampleRateKeepsChannelsAndScalesLength() {
		byte[] data = new byte[2000];
		for (int i = 0; i < data.length; i++) {
			data[i] = (byte) (i % 100);
		}
		BytePCM pcm = new BytePCM(2, 44100, 0, 2000, data);
		BytePCM resampled = pcm.changeSampleRate(22050);
		assertEquals(2, resampled.channels);
		assertEquals(22050, resampled.sampleRate);
		assertEquals(1000, resampled.len);
		assertEquals(0, resampled.start);
	}

	@Test
	public void bytePcmChangeChannelsMonoToStereoDoublesLength() {
		byte[] data = new byte[1000];
		BytePCM pcm = new BytePCM(1, 44100, 0, 1000, data);
		BytePCM stereo = pcm.changeChannels(2);
		assertEquals(2, stereo.channels);
		assertEquals(2000, stereo.len);
	}

	@Test
	public void pcmLoadDecodesRealWavFile() {
		PCM loaded = PCM.load("defaultsound/guide-gd.wav", null);
		assertNotNull(loaded, "PCM.load must restore file decoding (stub returned null)");
		assertTrue(loaded.channels > 0);
		assertTrue(loaded.sampleRate > 0);
		assertInstanceOf(short[].class, loaded.sample);
		assertTrue(((short[]) loaded.sample).length > 0);
	}

	@Test
	public void pcmLoadMissingFilePreservesNullContract() {
		assertNull(PCM.load("defaultsound/does-not-exist.wav", null));
	}

	@Test
	public void pcmLoadOutputSupportsSlicing() {
		PCM loaded = PCM.load("defaultsound/guide-gd.wav", null);
		assertNotNull(loaded);
		PCM sliced = loaded.slice(0, 0);
		assertNotNull(sliced, "loadSlice calls wav.slice on loaded PCM");
		assertEquals(loaded.channels, sliced.channels);
	}

	@Test
	public void stretchRateOneReturnsSameInstance() {
		float[] samples = new float[1024];
		FloatPCM pcm = new FloatPCM(1, 44100, 0, 1024, samples);
		assertSame(pcm, TimeStretchProcessor.stretch(pcm, 1.0f));
	}

	@Test
	public void stretchNullReturnsNull() {
		assertNull(TimeStretchProcessor.stretch(null, 2.0f));
	}

	@Test
	public void stretchBytePcmAtDoubleRateShrinksOutput() {
		byte[] data = new byte[44100];
		for (int i = 0; i < data.length; i++) {
			data[i] = (byte) (100 * Math.sin(2 * Math.PI * 440 * i / 44100));
		}
		BytePCM pcm = new BytePCM(1, 44100, 0, data.length, data);
		PCM stretched = TimeStretchProcessor.stretch(pcm, 2.0f);
		assertInstanceOf(FloatPCM.class, stretched);
		FloatPCM out = (FloatPCM) stretched;
		assertEquals(1, out.channels);
		assertEquals(44100, out.sampleRate);
		assertTrue(out.len > 0 && out.len < data.length);
	}

	@Test
	public void bytePcmSliceTrimsTrailingSilence() {
		byte[] data = new byte[40];
		for (int i = 0; i < 20; i++) {
			data[i] = 100;
		}
		BytePCM pcm = new BytePCM(2, 44100, 0, 40, data);
		BytePCM sliced = pcm.slice(0, 0);
		assertNotNull(sliced);
		assertEquals(2, sliced.channels);
		assertEquals(44100, sliced.sampleRate);
		assertEquals(0, sliced.start);
		assertEquals(20, sliced.len);
	}
}
