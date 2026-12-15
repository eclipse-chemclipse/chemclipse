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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import org.junit.jupiter.api.Test;

public class Bands_1_Test {

	private static final String ITEMS = "1670 | 1780 | C=O stretch; 2210 | 2260 | C≡N stretch";

	@Test
	public void testLoad() {

		Bands bands = new Bands(ITEMS);
		assertEquals(List.of(new Band(1670.0d, 1780.0d, "C=O stretch"), new Band(2210.0d, 2260.0d, "C≡N stretch")), bands);
	}

	@Test
	public void testLoadEmpty() {

		assertTrue(new Bands("").isEmpty());
		assertTrue(new Bands(null).isEmpty());
		assertTrue(new Bands().isEmpty());
	}

	@Test
	public void testLoadSkipsNotValidItems() {

		Bands bands = new Bands("1670 | 1780 | C=O stretch; broken; 2210 | stop | C≡N stretch; 2850 | 3000 | C-H stretch");
		assertEquals(List.of(new Band(1670.0d, 1780.0d, "C=O stretch"), new Band(2850.0d, 3000.0d, "C-H stretch")), bands);
	}

	@Test
	public void testLoadSkipsDuplicates() {

		Bands bands = new Bands(ITEMS);
		bands.load(ITEMS);
		bands.load("2850 | 3000 | C-H stretch");
		assertEquals(3, bands.size());
	}

	@Test
	public void testLoadLines() {

		assertEquals(new Bands(ITEMS), new Bands("1670 | 1780 | C=O stretch\n2210 | 2260 | C≡N stretch\n"));
	}

	@Test
	public void testSave() {

		assertEquals(ITEMS, new Bands(ITEMS).save());
		assertEquals("", new Bands().save());
	}

	@Test
	public void testExportAndImport() throws IOException {

		File file = Files.createTempFile("bands", Bands.FILE_EXTENSION).toFile();
		try {
			assertTrue(new Bands(ITEMS).exportItems(file));
			assertEquals(List.of("1670 | 1780 | C=O stretch", "2210 | 2260 | C≡N stretch"), Files.readAllLines(file.toPath(), StandardCharsets.UTF_8));

			Bands bands = new Bands("2850 | 3000 | C-H stretch; 1670 | 1780 | C=O stretch");
			assertTrue(bands.importItems(file));
			assertEquals(List.of(new Band(2850.0d, 3000.0d, "C-H stretch"), new Band(1670.0d, 1780.0d, "C=O stretch"), new Band(2210.0d, 2260.0d, "C≡N stretch")), bands);
		} finally {
			Files.deleteIfExists(file.toPath());
		}
	}

	@Test
	public void testImportMissingFile() {

		Bands bands = new Bands(ITEMS);
		assertFalse(bands.importItems(new File("does-not-exist" + Bands.FILE_EXTENSION)));
		assertEquals(2, bands.size());
	}

	@Test
	public void testFileName() {

		assertEquals("BandTable.txt", Bands.FILE_NAME);
		assertEquals("*.txt", Bands.FILTER_EXTENSION);
	}
}
