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
 * Galactic Lab Calc infrared spectrum of 2,2'-bipyridine (LABCALC.DX) in JCAMP-DX 4.24
 * with the XYDATA as large integers in ASCII free format numeric (AFFN).
 * The transmittance is given as a fraction (MINY 0, MAXY 1) instead of in percent, the model holds it in percent.
 * The expected values are taken from the header (NPOINTS, FIRSTX, LASTX, FIRSTY, MAXY, MINY).
 */
@TestInstance(Lifecycle.PER_CLASS)
public class LabCalc_ITest {

	private static final double X_TOLERANCE = 0.01;
	private static final double DELTA_X = (3699.742 - 249.741) / (3435 - 1);
	private static final double Y_TOLERANCE = 1E-4;

	private ISpectrumVSD spectrumVSD;
	private TreeSet<ISignalVSD> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/LABCALC.DX");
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

		assertEquals(3435, signals.size());
	}

	@Test
	public void testFirstSignal() {

		// FIRSTX is the lowest wavenumber, the signals are sorted ascending.
		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.first());
		assertEquals(249.741, signal.getWavenumber(), X_TOLERANCE);
		assertTrue(signal.isTransmittance());
		assertEquals(97.1056, signal.getTransmittance(), Y_TOLERANCE);
		assertEquals(-Math.log10(0.971056), signal.getAbsorbance(), 1E-6);
	}

	@Test
	public void testLastSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.last());
		// The line abscissas above 1000 1/CM are rounded to two decimals (3697.69 instead of 3697.7375).
		assertEquals(3699.742, signal.getWavenumber(), DELTA_X);
		assertEquals(1002329408 * 9.31323E-10 * 100, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testMaximum() {

		double maximum = signals.stream().mapToDouble(ISignalVSD::getY).max().orElseThrow();
		assertEquals(100, maximum, Y_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		ISignalVSD minimum = signals.stream().min(Comparator.comparingDouble(ISignalVSD::getY)).orElseThrow();
		assertEquals(0, minimum.getY(), Y_TOLERANCE);
		// strongest band: C-H out-of-plane bending
		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, minimum);
		assertEquals(756.089, signal.getWavenumber(), X_TOLERANCE);
		assertTrue(Double.isNaN(signal.getAbsorbance()));
	}
}
