package bms.player.beatoraja.audio;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import bms.model.BMSModel;
import bms.model.OsuDecoder;

/**
 * P0 osu-audio silence guard: hitsound slots 2-5 must resolve and
 * null WAV entries must skip instead of aborting the load.
 */
public class AudioNullWavGuardTest {

	@Test
	public void hitSoundBitsMapToReservedSlots() {
		assertEquals(2, OsuDecoder.hitSoundToWav(0));
		assertEquals(3, OsuDecoder.hitSoundToWav(2));
		assertEquals(4, OsuDecoder.hitSoundToWav(4));
		assertEquals(5, OsuDecoder.hitSoundToWav(8));
	}

	@Test
	public void decodeFillsConventionalHitsoundSlots() {
		String osu = "[General]\nAudioFilename: audio.mp3\n\n"
				+ "[Metadata]\nTitle:T\nArtist:A\nVersion:V\n\n"
				+ "[Difficulty]\nCircleSize:7\n\n"
				+ "[Events]\n\n"
				+ "[TimingPoints]\n0,500,4,2,0,100,1,0\n\n"
				+ "[HitObjects]\n256,192,1000,1,0,0:0:0:0:\n";
		BMSModel model = new OsuDecoder(0).decode(
				new ByteArrayInputStream(osu.getBytes(StandardCharsets.UTF_8)));
		assertNotNull(model);
		String[] wavs = model.getWavList();
		assertNotNull(wavs);
		assertEquals("audio.mp3", wavs[1]);
		assertEquals("normal-hitnormal.wav", wavs[OsuDecoder.WAV_NORMAL]);
		assertEquals("normal-hitwhistle.wav", wavs[OsuDecoder.WAV_WHISTLE]);
		assertEquals("normal-hitfinish.wav", wavs[OsuDecoder.WAV_FINISH]);
		assertEquals("normal-hitclap.wav", wavs[OsuDecoder.WAV_CLAP]);
	}

	@Test
	public void unresolvedEntriesSkipWhileLandmineStaysValid() {
		String[] wavs = new String[10];
		wavs[2] = "kick.wav";
		assertTrue(AbstractAudioDriver.isUnresolvedWavEntry(wavs, 10, 3));
		assertTrue(AbstractAudioDriver.isUnresolvedWavEntry(wavs, 10, 4));
		wavs[3] = "";
		assertTrue(AbstractAudioDriver.isUnresolvedWavEntry(wavs, 10, 3));
		assertFalse(AbstractAudioDriver.isUnresolvedWavEntry(wavs, 10, 2));
		assertFalse(AbstractAudioDriver.isUnresolvedWavEntry(wavs, 10, 10));
		assertFalse(AbstractAudioDriver.isUnresolvedWavEntry(wavs, 10, -1));
		assertTrue(AbstractAudioDriver.isUnresolvedWavEntry(null, 10, 2));
	}
}
