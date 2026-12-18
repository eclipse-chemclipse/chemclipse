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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.List;

import org.eclipse.chemclipse.msd.converter.imaging.ImageConverterMSI;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.IImagingMassSpectrum;
import org.eclipse.chemclipse.msd.model.imaging.IMassSpectrumImage;
import org.eclipse.chemclipse.msd.model.imaging.IPixelMassSpectrum;
import org.eclipse.chemclipse.processing.converter.ISupplier;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * The 3x3 pixel example is displayed as an image by the MSI adapter.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class ImageConverterMSI_ITest {

	private static final String CONVERTER_ID = "org.eclipse.chemclipse.msd.converter.supplier.imzml";

	private File importFile;
	private IMassSpectrumImage image;

	@BeforeAll
	public void setUp() {

		importFile = new File("testData/files/import/Tutorial_ImzMLFile.imzML");
		IProcessingInfo<IMassSpectrumImage> processingInfo = ImageConverterMSI.convert(importFile, new NullProgressMonitor());
		assertFalse(processingInfo.hasErrorMessages());
		image = processingInfo.getProcessingResult();
	}

	@Test
	public void testAdapterSupplier() {

		List<ISupplier> suppliers = ImageConverterMSI.getImageConverterSupport().getSupplier();
		ISupplier supplier = suppliers.stream().filter(s -> s.getId().equals(CONVERTER_ID + ImageConverterMSI.ADAPTER_ID_SUFFIX)).findFirst().orElse(null);
		assertNotNull(supplier);
		assertEquals("imzML Mass Spectra (*.imzML) [MSI Adapter]", supplier.getFilterName());
		assertEquals(".imzML", supplier.getFileExtension());
		assertTrue(supplier.isImportable());
		assertFalse(supplier.isExportable());
		assertTrue(supplier.isMatchMagicNumber(importFile));
	}

	@Test
	public void testConverterId() {

		IMassSpectrumImage adapted = ImageConverterMSI.convert(importFile, CONVERTER_ID + ImageConverterMSI.ADAPTER_ID_SUFFIX, new NullProgressMonitor()).getProcessingResult();
		assertNotNull(adapted);
		assertEquals(9, adapted.getMassSpectra().size());
	}

	@Test
	public void testDimension() {

		assertNotNull(image);
		assertFalse(image.isEmpty());
		assertEquals("Tutorial_ImzMLFile.imzML", image.getName());
		assertEquals(importFile, image.getFile());
		assertEquals(3, image.getWidth());
		assertEquals(3, image.getHeight());
		assertEquals(1, image.getStartX());
		assertEquals(1, image.getStartY());
		assertEquals(List.of(1), image.getLayers());
	}

	@Test
	public void testPixels() {

		IPixelMassSpectrum pixel = image.getPixel(2, 3, 1);
		assertNotNull(pixel);
		assertEquals(2, pixel.getPixelX());
		assertEquals(3, pixel.getPixelY());
		assertEquals(image.getMassSpectra().getMassSpectrum(8), pixel);
		assertNull(image.getPixel(4, 1, 1));
		assertNull(image.getPixel(1, 0, 1));
		assertNull(image.getPixel(1, 1, 2));
	}

	@Test
	public void testTotalSignals() {

		float[] signals = image.getTotalSignals(1);
		assertEquals(9, signals.length);
		assertEquals(811.608f, signals[0], 0.01f);
		assertEquals(992.388f, signals[1], 0.01f);
		assertEquals(1533.643f, signals[8], 0.01f);
		assertEquals(0.0f, image.getTotalSignals(2)[0]);
	}

	@Test
	public void testIonSignals() {

		IImagingMassSpectrum pixel = assertInstanceOf(IImagingMassSpectrum.class, image.getPixel(3, 2, 1));
		assertFalse(pixel.isLoaded());
		float[] signals = image.getIonSignals(1, 199.5d, 200.5d, new NullProgressMonitor());
		assertEquals(9, signals.length);
		assertFalse(pixel.isLoaded());
		assertTrue(signals[5] > 0);
		assertTrue(signals[5] < pixel.getTotalSignal());
		/*
		 * The signal doesn't change when the ions are loaded.
		 */
		assertFalse(pixel.getIons().isEmpty());
		assertTrue(pixel.isLoaded());
		assertEquals(signals[5], pixel.getIonSignal(199.5d, 200.5d), 0.0001f);
		assertEquals(pixel.getTotalSignal(), pixel.getIonSignal(0.0d, Double.MAX_VALUE), 0.01f);
	}
}
