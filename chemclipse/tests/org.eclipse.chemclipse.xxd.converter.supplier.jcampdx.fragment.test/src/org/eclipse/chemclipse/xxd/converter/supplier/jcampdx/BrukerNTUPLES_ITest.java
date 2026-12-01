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
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.File;
import java.util.List;

import org.eclipse.chemclipse.model.core.IComplexSignal;
import org.eclipse.chemclipse.model.core.IComplexSignalMeasurement;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.converter.ScanImportConverterNMR;
import org.eclipse.chemclipse.nmr.model.core.ISpectrumNMR;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * Bruker complex NMR spectrum as NTUPLES with the real part on page 1
 * and the imaginary part on page 2, both in DIF/DUP compressed form.
 * The expected values are taken from the header (VAR_DIM, FIRST, LAST, MIN, MAX, FACTOR).
 */
@TestInstance(Lifecycle.PER_CLASS)
public class BrukerNTUPLES_ITest {

	private static final double X_TOLERANCE = 0.01;
	private static final double X_FACTOR = 1.46728315937252;

	private IComplexSignalMeasurement<?> complexSignalMeasurement;
	private List<? extends IComplexSignal> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bruker/BRUKNTUP.DX");
		ScanImportConverterNMR importConverter = new ScanImportConverterNMR();
		IProcessingInfo<ISpectrumNMR> processingInfo = importConverter.convert(file, new NullProgressMonitor());
		complexSignalMeasurement = processingInfo.getProcessingResult().getComplexSignalMeasurements().iterator().next();
		signals = complexSignalMeasurement.getSignals();
	}

	@Test
	public void testLoading() {

		assertNotNull(complexSignalMeasurement);
	}

	@Test
	public void testSignals() {

		assertEquals(16384, signals.size());
	}

	@Test
	public void testFirstSignal() {

		IComplexSignal signal = signals.get(0);
		assertEquals(24038.5, signal.getX(), X_TOLERANCE);
		assertEquals(2254931, signal.getY());
		assertEquals(-6966283, signal.getImaginaryY());
	}

	@Test
	public void testSecondSignal() {

		IComplexSignal signal = signals.get(1);
		assertEquals(24038.5 - X_FACTOR, signal.getX(), X_TOLERANCE);
		assertEquals(-5251616, signal.getY());
		assertEquals(-7618714, signal.getImaginaryY());
	}

	@Test
	public void testLastSignal() {

		IComplexSignal signal = signals.get(signals.size() - 1);
		assertEquals(0, signal.getX(), X_TOLERANCE);
		assertEquals(1513177, signal.getY());
		assertEquals(-7303022, signal.getImaginaryY());
	}

	@Test
	public void testRealMaximum() {

		assertEquals(972201806, signals.stream().mapToDouble(IComplexSignal::getY).max().orElseThrow());
	}

	@Test
	public void testRealMinimum() {

		assertEquals(-27593239, signals.stream().mapToDouble(IComplexSignal::getY).min().orElseThrow());
	}

	@Test
	public void testImaginaryMaximum() {

		assertEquals(689619959, signals.stream().mapToDouble(IComplexSignal::getImaginaryY).max().orElseThrow());
	}

	@Test
	public void testImaginaryMinimum() {

		assertEquals(-680128135, signals.stream().mapToDouble(IComplexSignal::getImaginaryY).min().orElseThrow());
	}
}
