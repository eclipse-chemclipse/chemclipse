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
 * Bio-Rad Digilab FT-IR transmittance spectrum in AFFN form (Bio-Rad/example4.dx).
 * FIRSTY, MAXY and MINY are given in percent, but YFACTOR scales the data to a fraction:
 * the first value 394168300 * YFACTOR is 0.9398 while FIRSTY= 93.977.
 * The model holds the transmittance in percent, as the header states it.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class BioRadExample4_ITest {

	private static final double Y_FACTOR = 2.384185791E-9;
	private static final double PERCENT = 100;
	private static final double X_TOLERANCE = 0.01;
	private static final double Y_TOLERANCE = 1E-6;

	private ISpectrumVSD spectrumVSD;
	private TreeSet<ISignalVSD> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bio-Rad/example4.dx");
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

		assertEquals(3736, signals.size());
	}

	@Test
	public void testFirstSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.first());
		assertTrue(signal.isTransmittance());
		assertEquals(399.263973, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(93.97704601, signal.getTransmittance(), Y_TOLERANCE);
		assertEquals(394168300 * Y_FACTOR * PERCENT, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testLastSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.last());
		assertEquals(4001.31938, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(348230525 * Y_FACTOR * PERCENT, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testMaximum() {

		assertEquals(97.27165699, signals.stream().mapToDouble(ISignalVSD::getY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		assertEquals(-0.6489574909, signals.stream().mapToDouble(ISignalVSD::getY).min().orElseThrow(), Y_TOLERANCE);
	}
}
