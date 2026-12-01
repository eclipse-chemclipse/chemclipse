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
 * SpectraFile-IR transmittance spectrum of polyethylene (Bio-Rad/pe.dx) in PAC form, in percent.
 * FIRSTY=30462 is the unscaled first value.
 * The line abscissas are in units of XFACTOR=0.125 and drift from FIRSTX + n * DELTAX by up to one point,
 * so the last X is only within DELTAX of LASTX.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class BioRadPolyethylene_ITest {

	private static final double Y_FACTOR = 0.002834;
	private static final double DELTA_X = 1.0;
	private static final double X_TOLERANCE = 0.01;
	private static final double Y_TOLERANCE = 1E-9;

	private ISpectrumVSD spectrumVSD;
	private TreeSet<ISignalVSD> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bio-Rad/pe.dx");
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

		assertEquals(3601, signals.size());
	}

	@Test
	public void testFirstSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.first());
		assertTrue(signal.isTransmittance());
		assertEquals(400, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(30462 * Y_FACTOR, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testLastSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.last());
		assertEquals(4000, signal.getWavenumber(), DELTA_X);
		assertEquals(21020 * Y_FACTOR, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testMaximum() {

		// MAXY=90.68437
		assertEquals(31999 * Y_FACTOR, signals.stream().mapToDouble(ISignalVSD::getY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		assertEquals(1 * Y_FACTOR, signals.stream().mapToDouble(ISignalVSD::getY).min().orElseThrow(), Y_TOLERANCE);
	}
}
