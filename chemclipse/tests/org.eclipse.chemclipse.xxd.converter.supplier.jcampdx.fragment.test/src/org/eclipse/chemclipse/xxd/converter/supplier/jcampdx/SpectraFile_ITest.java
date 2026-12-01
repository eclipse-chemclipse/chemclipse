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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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
 * SPECTRAFILE-IR infrared spectrum of polyethylene (SPECFILE.DX) in JCAMP-DX 4.24
 * with the XYDATA in SQZ/DIF/DUP compressed form, where every value carries a no-op DUP count of one (S).
 * The abscissas are scaled by an XFACTOR of 0.125 and the transmittance is given in percent.
 * The expected values are taken from the header (NPOINTS, FIRSTX, LASTX, FIRSTY, MAXY, YFACTOR).
 */
@TestInstance(Lifecycle.PER_CLASS)
public class SpectraFile_ITest {

	private static final double X_TOLERANCE = 0.01;
	private static final double Y_FACTOR = 0.00312499;
	private static final double Y_TOLERANCE = 1E-6;

	private ISpectrumVSD spectrumVSD;
	private TreeSet<ISignalVSD> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/SPECFILE.DX");
		ScanImportConverter importConverter = new ScanImportConverter();
		IProcessingInfo<ISpectrumVSD> processingInfo = importConverter.convert(file, new NullProgressMonitor());
		spectrumVSD = processingInfo.getProcessingResult();
		signals = spectrumVSD.getScanVSD().getProcessedSignals();
	}

	@Test
	public void testLoading() {

		assertNotNull(spectrumVSD);
	}

	@Test
	public void testSignals() {

		// The last line only holds the abscissa and a Y check value, it adds no point.
		assertEquals(1801, signals.size());
	}

	@Test
	public void testFirstSignal() {

		// FIRSTX is the lowest wavenumber, the signals are sorted ascending.
		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.first());
		assertEquals(400, signal.getWavenumber(), X_TOLERANCE);
		assertTrue(signal.isTransmittance());
		// FIRSTY is 97.7404, the data holds C1276 (31276).
		assertEquals(31276 * Y_FACTOR, signal.getTransmittance(), Y_TOLERANCE);
		assertEquals(-Math.log10(31276 * Y_FACTOR / 100), signal.getAbsorbance(), Y_TOLERANCE);
	}

	@Test
	public void testLineAbscissa() {

		/*
		 * The line abscissas don't line up with DELTAX:
		 * the second line starts at 3519 * 0.125 = 439.875 with the check value of the 438 1/CM point.
		 */
		List<ISignalVSD> list = new ArrayList<>(signals);
		assertEquals(438, list.get(19).getX(), X_TOLERANCE);
		assertEquals(439.875 + 2, list.get(20).getX(), X_TOLERANCE);
	}

	@Test
	public void testLastSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.last());
		assertEquals(4000, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(26506 * Y_FACTOR, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testMaximum() {

		ISignalVSD maximum = signals.stream().max(Comparator.comparingDouble(ISignalVSD::getY)).orElseThrow();
		// MAXY is 99.999750 (32000), the data peaks at 31999.
		assertEquals(31999 * Y_FACTOR, maximum.getY(), Y_TOLERANCE);
		assertEquals(635.875, maximum.getX(), X_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		double minimum = signals.stream().mapToDouble(ISignalVSD::getY).min().orElseThrow();
		assertEquals(320 * Y_FACTOR, minimum, Y_TOLERANCE);
		// The C-H stretching bands of the CH2 groups saturate at 1 % transmittance.
		List<ISignalVSD> saturated = signals.stream().filter(signal -> signal.getY() == minimum).toList();
		assertEquals(9, saturated.size());
		for(ISignalVSD signal : saturated) {
			assertTrue(signal.getX() > 2840 && signal.getX() < 2920, "Unexpected band at " + signal.getX());
			ISignalInfrared signalInfrared = assertInstanceOf(ISignalInfrared.class, signal);
			assertEquals(2, signalInfrared.getAbsorbance(), 1E-5);
		}
	}
}
