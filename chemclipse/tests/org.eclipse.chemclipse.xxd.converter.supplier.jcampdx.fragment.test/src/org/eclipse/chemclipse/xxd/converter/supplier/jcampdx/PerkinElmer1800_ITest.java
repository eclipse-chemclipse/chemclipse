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
 * Perkin-Elmer 1800 FT-IR spectrum of isobutyl acrylate (PE1800.DX) in JCAMP-DX 4.24
 * with the XYDATA in ASCII free format numeric (AFFN) separated by plus signs.
 * The transmittance is given as a fraction that slightly exceeds 1 (MAXY 1.0189), the model holds it in percent.
 * The expected values are taken from the header (NPOINTS, FIRSTX, LASTX, FIRSTY, MAXY, MINY).
 */
@TestInstance(Lifecycle.PER_CLASS)
public class PerkinElmer1800_ITest {

	private static final double X_TOLERANCE = 0.01;
	private static final double Y_TOLERANCE = 1E-6;

	private ISpectrumVSD spectrumVSD;
	private TreeSet<ISignalVSD> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/PE1800.DX");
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

		assertEquals(3301, signals.size());
	}

	@Test
	public void testFirstSignal() {

		// FIRSTX is the highest wavenumber, the signals are sorted ascending.
		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.last());
		assertEquals(4000, signal.getWavenumber(), X_TOLERANCE);
		assertTrue(signal.isTransmittance());
		assertEquals(101.60, signal.getTransmittance(), Y_TOLERANCE);
		assertEquals(-Math.log10(1.0160), signal.getAbsorbance(), Y_TOLERANCE);
	}

	@Test
	public void testLastSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.first());
		assertEquals(700, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(101.24, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testMaximum() {

		ISignalVSD maximum = signals.stream().max(Comparator.comparingDouble(ISignalVSD::getY)).orElseThrow();
		assertEquals(101.89, maximum.getY(), Y_TOLERANCE);
		assertEquals(3853, maximum.getX(), X_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		ISignalVSD minimum = signals.stream().min(Comparator.comparingDouble(ISignalVSD::getY)).orElseThrow();
		assertEquals(86.31, minimum.getY(), Y_TOLERANCE);
		// strongest band: C-O-C stretching of the ester
		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, minimum);
		assertEquals(1189, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(-Math.log10(0.8631), signal.getAbsorbance(), Y_TOLERANCE);
	}
}
