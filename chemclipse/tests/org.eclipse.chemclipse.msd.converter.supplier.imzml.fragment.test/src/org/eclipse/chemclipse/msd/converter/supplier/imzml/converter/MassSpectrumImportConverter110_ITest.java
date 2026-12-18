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
package org.eclipse.chemclipse.msd.converter.supplier.imzml.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.IImagingMassSpectrum;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * Continuous mode example with a 3x3 pixel grid sharing one m/z array, 32-bit float.
 * https://github.com/OpenMS/OpenMS/tree/develop/share/OpenMS/examples
 */
@TestInstance(Lifecycle.PER_CLASS)
public class MassSpectrumImportConverter110_ITest {

	private IMassSpectra massSpectra;

	@BeforeAll
	public void setUp() {

		File importFile = new File("testData/files/import/Tutorial_ImzMLFile.imzML");
		MassSpectrumImportConverter converter = new MassSpectrumImportConverter();
		IProcessingInfo<IMassSpectra> processingInfo = converter.convert(importFile, new NullProgressMonitor());
		massSpectra = processingInfo.getProcessingResult();
	}

	@Test
	public void testMassSpectra() {

		assertNotNull(massSpectra);
		assertEquals("Tutorial_ImzMLFile.imzML", massSpectra.getName());
		assertEquals(9, massSpectra.size());
	}

	@Test
	public void testPixels() {

		for(int i = 0; i < 9; i++) {
			IImagingMassSpectrum massSpectrum = getMassSpectrum(i + 1);
			assertEquals(i % 3 + 1, massSpectrum.getPixelX());
			assertEquals(i / 3 + 1, massSpectrum.getPixelY());
			assertEquals(1, massSpectrum.getPixelZ());
		}
		assertEquals("X2Y3Z1", getMassSpectrum(8).getPosition());
	}

	@Test
	public void testMetadata() {

		IImagingMassSpectrum massSpectrum = getMassSpectrum(1);
		assertEquals("spectrum=1", massSpectrum.getDescription());
		assertEquals("LTQ FT Ultra", massSpectrum.getInstrument());
		assertEquals("Tutorial_ImzMLFile.imzML", massSpectrum.getName());
		assertEquals("Tutorial_ImzMLFile.ibd", massSpectrum.getBinaryDataFile().getName());
		assertEquals(1, massSpectrum.getMassSpectrometer());
		assertEquals(1, massSpectrum.getEditHistory().size());
		assertEquals("Conversion to mzML", massSpectrum.getEditHistory().get(0).getDescription());
	}

	@Test
	public void testProxy() {

		IImagingMassSpectrum massSpectrum = getMassSpectrum(2);
		assertFalse(massSpectrum.isLoaded());
		assertEquals(8399, massSpectrum.getNumberOfIons());
		float totalSignal = massSpectrum.getTotalSignal();
		assertEquals(992.388f, totalSignal, 0.01f);
		assertFalse(massSpectrum.isLoaded());
		assertEquals(8399, massSpectrum.getIons().size());
		assertTrue(massSpectrum.isLoaded());
		assertEquals(totalSignal, massSpectrum.getTotalSignal());
	}

	@Test
	public void testFirstSpectrum() {

		IImagingMassSpectrum massSpectrum = getMassSpectrum(1);
		assertEquals(811.608f, massSpectrum.getTotalSignal(), 0.01f);
		assertEquals(8399, massSpectrum.getNumberOfIons());
		assertEquals(100.0, massSpectrum.getLowestIon().getIon());
		assertEquals(800.0, massSpectrum.getHighestIon().getIon());
		assertEquals(200.0238, massSpectrum.getBasePeak(), 0.0001);
		assertEquals(0.9f, massSpectrum.getBasePeakAbundance(), 0.0001f);
	}

	@Test
	public void testLastSpectrum() {

		IImagingMassSpectrum massSpectrum = getMassSpectrum(9);
		assertEquals(1533.643f, massSpectrum.getTotalSignal(), 0.01f);
		assertEquals(679.9714, massSpectrum.getBasePeak(), 0.0001);
		assertEquals(1.7f, massSpectrum.getBasePeakAbundance(), 0.0001f);
	}

	@Test
	public void testDeepCopy() throws CloneNotSupportedException {

		IImagingMassSpectrum massSpectrum = getMassSpectrum(5);
		IImagingMassSpectrum copy = assertInstanceOf(IImagingMassSpectrum.class, massSpectrum.makeDeepCopy());
		assertEquals(8399, copy.getNumberOfIons());
		assertEquals(massSpectrum.getTotalSignal(), copy.getTotalSignal(), 0.001f);
		assertEquals(massSpectrum.getBasePeak(), copy.getBasePeak());
		assertEquals("X2Y2Z1", copy.getPosition());
	}

	private IImagingMassSpectrum getMassSpectrum(int i) {

		return assertInstanceOf(IImagingMassSpectrum.class, massSpectra.getMassSpectrum(i));
	}
}
