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
package org.eclipse.chemclipse.xxd.converter.supplier.jcampdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.Comparator;
import java.util.TreeSet;

import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.vsd.converter.supplier.jcampdx.converter.ScanImportConverter;
import org.eclipse.chemclipse.vsd.model.core.ISignalInfrared;
import org.eclipse.chemclipse.vsd.model.core.ISignalVSD;
import org.eclipse.chemclipse.vsd.model.core.ISpectrumVSD;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * Transmittance spectrum of blue paint from wood in AFFN form (Bio-Rad/paint.dx).
 * The units are in mixed case (YUNITS= Transmittance) and the transmittance is in percent.
 * It exceeds 100 % (MAXY= 106.416), which gives a negative absorbance.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class BioRadPaint1_ITest {

	private static final double Y_FACTOR = 0.00105072;
	private static final double X_TOLERANCE = 0.01;
	private static final double Y_TOLERANCE = 1E-9;

	private ISpectrumVSD spectrumVSD;
	private TreeSet<ISignalVSD> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bio-Rad/paint.dx");
		ScanImportConverter importConverter = new ScanImportConverter();
		IProcessingInfo<ISpectrumVSD> processingInfo = importConverter.convert(file, new NullProgressMonitor());
		spectrumVSD = processingInfo.getProcessingResult();
		assertNotNull(spectrumVSD, "The file could not be imported.");
		signals = spectrumVSD.getScanVSD().getProcessedSignals();
	}

	@Test
	public void testLoading() {

		assertNotNull(spectrumVSD);
	}

	@Test
	public void testSignals() {

		assertEquals(1738, signals.size());
	}

	@Test
	public void testFirstSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.first());
		assertTrue(signal.isTransmittance());
		assertEquals(650.052, signal.getWavenumber(), X_TOLERANCE);
		// FIRSTY= 60.6621
		assertEquals(57733 * Y_FACTOR, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testLastSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.last());
		assertEquals(4000.62, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(90798 * Y_FACTOR, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testMaximum() {

		// MAXY= 106.416
		assertEquals(101279 * Y_FACTOR, signals.stream().mapToDouble(ISignalVSD::getY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		// MINY= 37.5585
		assertEquals(35745 * Y_FACTOR, signals.stream().mapToDouble(ISignalVSD::getY).min().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testTransmittanceAboveHundredPercent() {

		ISignalVSD maximum = signals.stream().max(Comparator.comparingDouble(ISignalVSD::getY)).orElseThrow();
		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, maximum);
		assertTrue(signal.getTransmittance() > 100);
		assertTrue(signal.getAbsorbance() < 0);
	}
}
