/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Matthias Mailänder - initial API and implementation
 *******************************************************************************/
package org.eclipse.chemclipse.vsd.identifier.bands.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;

import org.eclipse.chemclipse.support.settings.serialization.JSONSerialization;
import org.eclipse.chemclipse.vsd.identifier.bands.model.Band;
import org.eclipse.chemclipse.vsd.identifier.bands.util.BandListUtil;
import org.junit.jupiter.api.Test;

public class BandIdentifierSettings_1_Test {

	@Test
	public void testPrefilledWithDefaults() {

		BandIdentifierSettings settings = new BandIdentifierSettings();
		assertEquals(BandIdentifierSettings.DEFAULT_BANDS, settings.getBands());
	}

	/*
	 * A default that can't be read or that is a duplicate would be dropped silently.
	 * This holds for whatever the table is pre-filled with, also for no bands at all.
	 */
	@Test
	public void testDefaultsAreValid() {

		List<String> items = BandListUtil.split(BandIdentifierSettings.DEFAULT_BANDS);
		for(String item : items) {
			assertNull(BandListUtil.validate(item), item);
		}
		assertEquals(items.size(), new BandIdentifierSettings().getBandList().size());
	}

	@Test
	public void testSetBands() {

		BandIdentifierSettings settings = new BandIdentifierSettings();
		settings.setBands("1670 | 1780 | C=O stretch");
		assertEquals(List.of(new Band(1670.0d, 1780.0d, "C=O stretch")), settings.getBandList());
		settings.setBands(null);
		assertEquals("", settings.getBands());
		assertTrue(settings.getBandList().isEmpty());
	}

	@Test
	public void testSetBandList() {

		BandIdentifierSettings settings = new BandIdentifierSettings();
		settings.setBandList(List.of(new Band(1670.0d, 1780.0d, "C=O stretch"), new Band(2850.0d, 3000.0d, "C-H stretch")));
		assertEquals("1670 | 1780 | C=O stretch; 2850 | 3000 | C-H stretch", settings.getBands());
	}

	/*
	 * The settings are stored as JSON in the process methods and preferences.
	 */
	@Test
	public void testSerialization() throws IOException {

		JSONSerialization serialization = new JSONSerialization();
		BandIdentifierSettings settings = new BandIdentifierSettings();
		settings.setBands("2210 | 2260 | C≡N stretch");
		String content = serialization.toString(settings);
		assertTrue(content.contains("\"Bands\""), content);
		assertFalse(content.contains("bandList"), content);

		BandIdentifierSettings restored = new BandIdentifierSettings();
		serialization.updateFromString(restored, content);
		assertEquals(List.of(new Band(2210.0d, 2260.0d, "C≡N stretch")), restored.getBandList());
	}
}
