package bms.player.beatoraja.skin;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.badlogic.gdx.utils.IntMap;

import bms.player.beatoraja.Resolution;
import bms.player.beatoraja.SkinConfig;

/**
 * Headless regression tests for Skin construction and offset wiring.
 * Locks in the 5.238.1 fixes: Skin(SkinHeader) constructor and the
 * IntMap-to-Map setOffset overload used by the LR2 skin loader.
 */
public class SkinOffsetTest {

	@Test
	public void skinResolutionScalesDimensions() {
		Skin skin = new Skin(Resolution.SD, Resolution.FULLHD);
		assertEquals(1920f, skin.getWidth());
		assertEquals(1080f, skin.getHeight());
		assertEquals(3.0, skin.getScaleX(), 1e-9);
		assertEquals(2.25, skin.getScaleY(), 1e-9);
	}

	@Test
	public void skinHeaderCtorFallsBackToSdWhenResolutionsMissing() {
		Skin skin = new Skin(new SkinHeader());
		assertEquals(640f, skin.getWidth());
		assertEquals(480f, skin.getHeight());
	}

	@Test
	public void skinHeaderCtorUsesGivenResolutions() {
		SkinHeader header = new SkinHeader();
		header.setSourceResolution(Resolution.SD);
		header.setDestinationResolution(Resolution.HD);
		Skin skin = new Skin(header);
		assertSame(header, skin.header);
		assertEquals(1280f, skin.getWidth());
		assertEquals(720f, skin.getHeight());
	}

	@Test
	public void setOffsetIntMapConvertsToMap() {
		IntMap<SkinConfig.Offset> offsets = new IntMap<SkinConfig.Offset>();
		SkinConfig.Offset first = new SkinConfig.Offset();
		first.x = 10;
		SkinConfig.Offset second = new SkinConfig.Offset();
		second.x = 20;
		offsets.put(3, first);
		offsets.put(7, second);

		Skin skin = new Skin(Resolution.SD, Resolution.SD);
		skin.setOffset(offsets);

		assertEquals(2, skin.getOffset().size());
		assertSame(first, skin.getOffset().get(3));
		assertSame(second, skin.getOffset().get(7));
	}
}
