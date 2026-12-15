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
package org.eclipse.chemclipse.vsd.identifier.bands.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class Band_1_Test {

	@Test
	public void testContains() {

		Band band = new Band(1670.0d, 1780.0d, "C=O stretch");
		assertTrue(band.contains(1716.0d));
		assertFalse(band.contains(1669.9d));
		assertFalse(band.contains(1780.1d));
	}

	@Test
	public void testContainsBorders() {

		Band band = new Band(1670.0d, 1780.0d, "C=O stretch");
		assertTrue(band.contains(1670.0d));
		assertTrue(band.contains(1780.0d));
	}

	@Test
	public void testContainsReversedRange() {

		Band band = new Band(1780.0d, 1670.0d, "C=O stretch");
		assertTrue(band.contains(1716.0d));
		assertTrue(band.contains(1670.0d));
		assertTrue(band.contains(1780.0d));
		assertFalse(band.contains(1800.0d));
	}

	@Test
	public void testContainsNotANumber() {

		assertFalse(new Band(1670.0d, 1780.0d, "C=O stretch").contains(Double.NaN));
	}

	@Test
	public void testLabel() {

		assertEquals("C=O stretch", new Band(1670.0d, 1780.0d, "  C=O stretch ").getLabel());
		assertEquals("", new Band(1670.0d, 1780.0d, null).getLabel());
		assertEquals("", new Band().getLabel());
	}

	@Test
	public void testEquals() {

		Band band = new Band(1670.0d, 1780.0d, "C=O stretch");
		assertEquals(band, new Band(1670.0d, 1780.0d, "C=O stretch"));
		assertEquals(band.hashCode(), new Band(1670.0d, 1780.0d, "C=O stretch").hashCode());
		assertNotEquals(band, new Band(1671.0d, 1780.0d, "C=O stretch"));
		assertNotEquals(band, new Band(1670.0d, 1781.0d, "C=O stretch"));
		assertNotEquals(band, new Band(1670.0d, 1780.0d, "C=C stretch"));
	}

	@Test
	public void testCopyFrom() {

		Band band = new Band(1670.0d, 1780.0d, "C=O stretch");
		band.copyFrom(new Band(1620.0d, 1680.0d, "C=C stretch"));
		assertEquals(new Band(1620.0d, 1680.0d, "C=C stretch"), band);
		band.copyFrom(null);
		assertEquals(new Band(1620.0d, 1680.0d, "C=C stretch"), band);
	}
}
