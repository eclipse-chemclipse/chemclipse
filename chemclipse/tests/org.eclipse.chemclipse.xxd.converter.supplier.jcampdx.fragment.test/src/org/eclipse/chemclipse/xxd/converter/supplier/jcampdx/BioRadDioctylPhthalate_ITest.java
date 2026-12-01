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
 * Perkin-Elmer 280 spectrum of dioctyl phthalate as a cast film (Bio-Rad/dop.dx).
 * The transmittance is stored as a fraction (MAXY=0.9600), the model holds it in percent.
 * X decreases from FIRSTX=4000 to LASTX=600 although DELTAX=1.00 is positive.
 * The file ends with a DOS end-of-file character (0x1A) after ##END=.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class BioRadDioctylPhthalate_ITest {

	private static final double Y_FACTOR = 1E-4;
	private static final double PERCENT = 100;
	private static final double X_TOLERANCE = 0.01;
	private static final double Y_TOLERANCE = 1E-9;

	private ISpectrumVSD spectrumVSD;
	private TreeSet<ISignalVSD> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bio-Rad/dop.dx");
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

		assertEquals(3401, signals.size());
	}

	@Test
	public void testFirstSignal() {

		// FIRSTX is the highest wavenumber, the signals are sorted ascending.
		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.last());
		assertTrue(signal.isTransmittance());
		assertEquals(4000, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(9530 * Y_FACTOR * PERCENT, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testSecondSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.lower(signals.last()));
		assertEquals(3999, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(9530 * Y_FACTOR * PERCENT, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testLastSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.first());
		assertEquals(600, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(9270 * Y_FACTOR * PERCENT, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testMaximum() {

		// MAXY=0.9600
		assertEquals(9600 * Y_FACTOR * PERCENT, signals.stream().mapToDouble(ISignalVSD::getY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		// MINY=0.1320
		assertEquals(1320 * Y_FACTOR * PERCENT, signals.stream().mapToDouble(ISignalVSD::getY).min().orElseThrow(), Y_TOLERANCE);
	}
}
