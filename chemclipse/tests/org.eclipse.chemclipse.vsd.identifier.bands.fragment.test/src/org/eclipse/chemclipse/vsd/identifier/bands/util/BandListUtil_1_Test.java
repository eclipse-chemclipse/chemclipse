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
package org.eclipse.chemclipse.vsd.identifier.bands.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.eclipse.chemclipse.vsd.identifier.bands.model.Band;
import org.junit.jupiter.api.Test;

public class BandListUtil_1_Test {

	@Test
	public void testParse() {

		assertEquals(new Band(1670.0d, 1780.0d, "C=O stretch"), BandListUtil.parse("1670 | 1780 | C=O stretch"));
	}

	@Test
	public void testParseExample() {

		assertNull(BandListUtil.validate(BandListUtil.EXAMPLE));
		assertNotNull(BandListUtil.parse(BandListUtil.EXAMPLE));
	}

	@Test
	public void testParseWithoutSpaces() {

		assertEquals(new Band(1670.5d, 1780.25d, "C=O stretch"), BandListUtil.parse("1670.5|1780.25|C=O stretch"));
	}

	@Test
	public void testParseReversedRange() {

		assertEquals(new Band(3550.0d, 3200.0d, "O-H stretch"), BandListUtil.parse(" 3550 | 3200 | O-H stretch "));
	}

	@Test
	public void testParseNegativeWavenumber() {

		assertEquals(new Band(-150.0d, -50.0d, "Anti-Stokes"), BandListUtil.parse("-150 | -50 | Anti-Stokes"));
	}

	@Test
	public void testNotValid() {

		assertNotNull(BandListUtil.validate(null));
		assertNotNull(BandListUtil.validate(""));
		assertNotNull(BandListUtil.validate("   "));
		assertNotNull(BandListUtil.validate("1670 | 1780"));
		assertNotNull(BandListUtil.validate("1670 | 1780 | "));
		assertNotNull(BandListUtil.validate("start | 1780 | C=O stretch"));
		assertNotNull(BandListUtil.validate("1670 | stop | C=O stretch"));
		assertNotNull(BandListUtil.validate("1670 | NaN | C=O stretch"));
		assertNotNull(BandListUtil.validate("1670 | 1780 | C=O | stretch"));
		assertNotNull(BandListUtil.validate("1670 | 1780 | C=O; stretch"));
	}

	@Test
	public void testParseNotValid() {

		assertNull(BandListUtil.parse(null));
		assertNull(BandListUtil.parse("1670 | 1780"));
		assertNull(BandListUtil.parse("1670 | stop | C=O stretch"));
	}

	@Test
	public void testFormat() {

		assertEquals("1670 | 1780 | C=O stretch", BandListUtil.format(new Band(1670.0d, 1780.0d, "C=O stretch")));
		assertEquals("1670.5 | 1780.125 | C=O stretch", BandListUtil.format(new Band(1670.5d, 1780.1251d, "C=O stretch")));
	}

	@Test
	public void testFormatWavenumber() {

		assertEquals("1670", BandListUtil.format(1670.0d));
		assertEquals("1670.5", BandListUtil.format(1670.5d));
		assertEquals("-150", BandListUtil.format(-150.0d));
	}

	@Test
	public void testRoundTrip() {

		Band band = new Band(2210.0d, 2260.0d, "C≡N stretch");
		assertEquals(band, BandListUtil.parse(BandListUtil.format(band)));
	}

	@Test
	public void testSplitByToken() {

		assertEquals(List.of("1670 | 1780 | C=O stretch", "2850 | 3000 | C-H stretch"), BandListUtil.split("1670 | 1780 | C=O stretch; 2850 | 3000 | C-H stretch;"));
	}

	@Test
	public void testSplitByLine() {

		assertEquals(List.of("1670 | 1780 | C=O stretch", "2850 | 3000 | C-H stretch"), BandListUtil.split("1670 | 1780 | C=O stretch\r\n\n2850 | 3000 | C-H stretch\n"));
	}

	@Test
	public void testSplitEmpty() {

		assertTrue(BandListUtil.split(null).isEmpty());
		assertTrue(BandListUtil.split("").isEmpty());
		assertTrue(BandListUtil.split(" ; ").isEmpty());
	}

	@Test
	public void testValidLabel() {

		assertTrue(BandListUtil.isValidLabel("C=O stretch (ester)"));
		assertFalse(BandListUtil.isValidLabel(null));
		assertFalse(BandListUtil.isValidLabel(" "));
		assertFalse(BandListUtil.isValidLabel("C=O | stretch"));
		assertFalse(BandListUtil.isValidLabel("C=O; stretch"));
		assertFalse(BandListUtil.isValidLabel("C=O\nstretch"));
	}

	@Test
	public void testNumber() {

		assertTrue(BandListUtil.isNumber(" 1670.5 "));
		assertFalse(BandListUtil.isNumber(null));
		assertFalse(BandListUtil.isNumber(""));
		assertFalse(BandListUtil.isNumber("1670,5"));
		assertFalse(BandListUtil.isNumber("Infinity"));
	}
}
