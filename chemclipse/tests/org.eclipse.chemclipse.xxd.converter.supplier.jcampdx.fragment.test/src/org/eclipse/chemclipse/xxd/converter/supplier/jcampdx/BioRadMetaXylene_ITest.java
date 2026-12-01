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
 * Lab Calc export of an m-xylene absorbance spectrum in AFFN form (Bio-Rad/m-xyl.dx).
 * The first line is broken: "##TITLE= ##JCAMP-DX= 4.24" holds both labels.
 * The line abscissas are rounded, the last one (3996.18) is 0.09 below FIRSTX + 3522 * DELTAX.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class BioRadMetaXylene_ITest {

	private static final double Y_FACTOR = 9.31323E-10;
	private static final double X_TOLERANCE = 0.1;
	private static final double Y_TOLERANCE = 1E-9;

	private ISpectrumVSD spectrumVSD;
	private TreeSet<ISignalVSD> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bio-Rad/m-xyl.dx");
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

		assertEquals(3527, signals.size());
	}

	@Test
	public void testFirstSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.first());
		assertFalse(signal.isTransmittance());
		assertEquals(599.826, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(847577088 * Y_FACTOR, signal.getAbsorbance(), Y_TOLERANCE);
	}

	@Test
	public void testLastSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.last());
		assertEquals(4000.13, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(8126464 * Y_FACTOR, signal.getAbsorbance(), Y_TOLERANCE);
	}

	@Test
	public void testMaximum() {

		// MAXY= 1.8338
		assertEquals(1969029120 * Y_FACTOR, signals.stream().mapToDouble(ISignalVSD::getY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		// MINY= .0025634
		assertEquals(2752512 * Y_FACTOR, signals.stream().mapToDouble(ISignalVSD::getY).min().orElseThrow(), Y_TOLERANCE);
	}
}
