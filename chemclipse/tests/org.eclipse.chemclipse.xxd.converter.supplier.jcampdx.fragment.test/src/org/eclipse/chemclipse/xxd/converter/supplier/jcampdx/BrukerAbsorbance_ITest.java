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
 * Bruker FT-IR absorbance spectrum (BRUKER2.JCM) with the XYDATA in SQZ/DIF/DUP compressed form.
 * The expected values are taken from the header (NPOINTS, FIRSTX, LASTX, FIRSTY, MAXY, MINY).
 */
@TestInstance(Lifecycle.PER_CLASS)
public class BrukerAbsorbance_ITest {

	private static final double X_TOLERANCE = 0.01;
	private static final double Y_TOLERANCE = 2.441406250E-4; // YFACTOR

	private ISpectrumVSD spectrumVSD;
	private TreeSet<ISignalVSD> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bruker/BRUKER2.JCM");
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

		assertEquals(3735, signals.size());
	}

	@Test
	public void testFirstSignal() {

		// FIRSTX is the highest wavenumber, the signals are sorted ascending.
		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.last());
		assertEquals(4000.655017, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(4.064083099E-2, signal.getAbsorbance(), Y_TOLERANCE);
		// Same spectrum as BRUKER1.JCM, whose FIRSTY is the transmittance in percent.
		assertEquals(91.06659889, signal.getTransmittance(), 0.1);
	}

	@Test
	public void testLastSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.first());
		assertEquals(400.1619262, signal.getWavenumber(), X_TOLERANCE);
	}

	@Test
	public void testMaximum() {

		double maximum = signals.stream().mapToDouble(ISignalVSD::getY).max().orElseThrow();
		assertEquals(5.0, maximum, Y_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		double minimum = signals.stream().mapToDouble(ISignalVSD::getY).min().orElseThrow();
		assertEquals(1.847267150E-2, minimum, Y_TOLERANCE);
	}
}
