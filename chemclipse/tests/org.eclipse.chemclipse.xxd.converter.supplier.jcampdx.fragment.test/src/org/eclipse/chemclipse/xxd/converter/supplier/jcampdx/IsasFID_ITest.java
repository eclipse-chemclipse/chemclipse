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
import org.eclipse.chemclipse.nmr.model.core.AcquisitionParameter;
import org.eclipse.chemclipse.nmr.model.core.IMeasurementFID;
import org.eclipse.chemclipse.nmr.model.core.ISpectrumNMR;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * ISAS Dortmund ^13C NMR free induction decay of ethylbenzene in CDCl3 (TESTFID.DX), JEOL GX 400.
 * The time domain data is stored as NTUPLES with the real part on page 1 and the imaginary part on page 2,
 * both in DIF/DUP compressed form with a Y check value on a separate line and a "checkpoint" comment.
 * Every line, the labels included, is indented by a space.
 * The expected values are taken from the header (VAR_DIM, FIRST, LAST, MIN, MAX, FACTOR),
 * which gives the ordinates rounded to integers.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class IsasFID_ITest {

	private static final double X_TOLERANCE = 1E-6;
	private static final double Y_TOLERANCE = 1;
	private static final double DWELL_TIME = 0.6815317 / 16383;

	private final File file = new File("testData/TESTFID.DX");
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
		assertInstanceOf(IMeasurementFID.class, complexSignalMeasurement);
	}

	@Test
	public void testAcquisitionParameter() {

		IMeasurementFID measurementFID = assertInstanceOf(IMeasurementFID.class, complexSignalMeasurement);
		AcquisitionParameter acquisitionParameter = measurementFID.getAcquisitionParameter();
		assertEquals(16384, acquisitionParameter.getNumberOfPoints());
		assertEquals(100.4, acquisitionParameter.getSpectrometerFrequency().doubleValue(), 1E-6);
		// the reciprocal of the dwell time, FACTOR of X
		assertEquals(1 / 0.4159993E-04, acquisitionParameter.getSpectralWidth().doubleValue(), 0.01);
	}

	@Test
	public void testSignals() {

		assertEquals(16384, signals.size());
	}

	@Test
	public void testFirstSignal() {

		IComplexSignal signal = signals.get(0);
		assertEquals(0, signal.getX(), X_TOLERANCE);
		assertEquals(2980, signal.getY(), Y_TOLERANCE);
		assertEquals(6215, signal.getImaginaryY(), Y_TOLERANCE);
	}

	@Test
	public void testSecondSignal() {

		IComplexSignal signal = signals.get(1);
		assertEquals(DWELL_TIME, signal.getX(), X_TOLERANCE);
	}

	@Test
	public void testLastSignal() {

		IComplexSignal signal = signals.get(signals.size() - 1);
		assertEquals(0.6815317, signal.getX(), X_TOLERANCE);
		assertEquals(-60242, signal.getY(), Y_TOLERANCE);
		assertEquals(-6063, signal.getImaginaryY(), Y_TOLERANCE);
	}

	@Test
	public void testRealMaximum() {

		assertEquals(149236, signals.stream().mapToDouble(IComplexSignal::getY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testRealMinimum() {

		assertEquals(-170402, signals.stream().mapToDouble(IComplexSignal::getY).min().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testImaginaryMaximum() {

		assertEquals(161916, signals.stream().mapToDouble(IComplexSignal::getImaginaryY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testImaginaryMinimum() {

		assertEquals(-165286, signals.stream().mapToDouble(IComplexSignal::getImaginaryY).min().orElseThrow(), Y_TOLERANCE);
	}
}
