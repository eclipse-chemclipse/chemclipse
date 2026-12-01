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
import static org.junit.jupiter.api.Assertions.assertFalse;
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
 * Sadtler Research Laboratories absorbance spectrum in AFFN form with a step of 4 cm⁻¹ (Bio-Rad/sr69.dx).
 * The TITLE is empty, ##DATATYPE is spelled without a space and MAXY is missing.
 * The file ends with a DOS end-of-file character (0x1A) after ##END=.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class BioRadSadtler_ITest {

	private static final double Y_FACTOR = 3.333E-5;
	private static final double X_TOLERANCE = 0.01;
	private static final double Y_TOLERANCE = 1E-9;

	private ISpectrumVSD spectrumVSD;
	private TreeSet<ISignalVSD> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bio-Rad/sr69.dx");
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

		assertEquals(801, signals.size());
	}

	@Test
	public void testFirstSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.first());
		assertFalse(signal.isTransmittance());
		assertEquals(500, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(0, signal.getAbsorbance(), Y_TOLERANCE);
	}

	@Test
	public void testSecondSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.higher(signals.first()));
		assertEquals(504, signal.getWavenumber(), X_TOLERANCE);
	}

	@Test
	public void testLastSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.last());
		assertEquals(3700, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(0, signal.getAbsorbance(), Y_TOLERANCE);
	}

	@Test
	public void testMaximum() {

		assertEquals(29999 * Y_FACTOR, signals.stream().mapToDouble(ISignalVSD::getY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		assertEquals(0, signals.stream().mapToDouble(ISignalVSD::getY).min().orElseThrow(), Y_TOLERANCE);
	}
}
