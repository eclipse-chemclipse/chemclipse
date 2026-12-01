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
import java.util.List;

import org.eclipse.chemclipse.model.core.IComplexSignal;
import org.eclipse.chemclipse.model.core.IComplexSignalMeasurement;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.converter.ScanImportConverterNMR;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.io.FileContentMatcherNMR;
import org.eclipse.chemclipse.nmr.model.core.ISpectrumMeasurement;
import org.eclipse.chemclipse.nmr.model.core.ISpectrumNMR;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * ISAS Dortmund ^13C NMR spectrum of ethylbenzene in CDCl3 (TESTNTUP.DX), JEOL GX 400.
 * The frequency domain data is stored as NTUPLES with the real part on page 1 and the imaginary part on page 2,
 * both in DIF/DUP compressed form, running from high to low frequency, with a Y check value on a separate line
 * and a "checkpoint" comment. Every line, the labels included, is indented by a space.
 * It is the same spectrum as BRUKNTUP.DX, but with ordinates scaled to 16 bit integers.
 * The expected values are taken from the header (VAR_DIM, FIRST, LAST, MIN, MAX, FACTOR).
 */
@TestInstance(Lifecycle.PER_CLASS)
public class IsasNTUPLES_ITest {

	private static final double X_TOLERANCE = 0.01;
	private static final double Y_TOLERANCE = 1;
	private static final double X_FACTOR = 0.1467283E+01;
	private static final double REAL_FACTOR = 0.2967015003E+05;
	private static final double IMAGINARY_FACTOR = 0.2104617328E+05;

	private final File file = new File("testData/TESTNTUP.DX");
	private IComplexSignalMeasurement<?> complexSignalMeasurement;
	private List<? extends IComplexSignal> signals;

	@BeforeAll
	public void setUp() {

		ScanImportConverterNMR importConverter = new ScanImportConverterNMR();
		IProcessingInfo<ISpectrumNMR> processingInfo = importConverter.convert(file, new NullProgressMonitor());
		ISpectrumNMR spectrumNMR = processingInfo.getProcessingResult();
		assertNotNull(spectrumNMR);
		complexSignalMeasurement = spectrumNMR.getComplexSignalMeasurements().iterator().next();
		signals = complexSignalMeasurement.getSignals();
	}

	@Test
	public void testFileContentMatcher() {

		assertTrue(new FileContentMatcherNMR().checkFileFormat(file));
	}

	@Test
	public void testLoading() {

		assertNotNull(complexSignalMeasurement);
		assertInstanceOf(ISpectrumMeasurement.class, complexSignalMeasurement);
	}

	@Test
	public void testSignals() {

		assertEquals(16384, signals.size());
	}

	@Test
	public void testFirstSignal() {

		IComplexSignal signal = signals.get(0);
		assertEquals(24038.5, signal.getX(), X_TOLERANCE);
		assertEquals(2254931, signal.getY(), Y_TOLERANCE);
		assertEquals(-6966283, signal.getImaginaryY(), Y_TOLERANCE);
	}

	@Test
	public void testSecondSignal() {

		IComplexSignal signal = signals.get(1);
		assertEquals(16382 * X_FACTOR, signal.getX(), X_TOLERANCE);
		assertEquals(-177 * REAL_FACTOR, signal.getY(), Y_TOLERANCE);
		assertEquals(-362 * IMAGINARY_FACTOR, signal.getImaginaryY(), Y_TOLERANCE);
	}

	@Test
	public void testLastSignal() {

		IComplexSignal signal = signals.get(signals.size() - 1);
		assertEquals(0, signal.getX(), X_TOLERANCE);
		assertEquals(1513178, signal.getY(), Y_TOLERANCE);
		assertEquals(-7303022, signal.getImaginaryY(), Y_TOLERANCE);
	}

	@Test
	public void testRealMaximum() {

		assertEquals(972201806, signals.stream().mapToDouble(IComplexSignal::getY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testRealMinimum() {

		assertEquals(-27593240, signals.stream().mapToDouble(IComplexSignal::getY).min().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testImaginaryMaximum() {

		assertEquals(689619960, signals.stream().mapToDouble(IComplexSignal::getImaginaryY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testImaginaryMinimum() {

		assertEquals(-680128136, signals.stream().mapToDouble(IComplexSignal::getImaginaryY).min().orElseThrow(), Y_TOLERANCE);
	}
}
