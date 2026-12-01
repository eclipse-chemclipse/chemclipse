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
 * Bruker WIN-NMR 1D spectrum (bruker1.dx) with the full acqus parameter block
 * and the XYDATA in SQZ/DIF/DUP compressed form, scaled by a non-trivial YFACTOR.
 * The X values in the data lines are point indices, scaled by XFACTOR.
 * The last line only holds the Y check value, it must not add a point.
 * The header claims FIRSTY= 0, which does not match the data.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class BrukerWinNMR1_ITest {

	private static final double X_FACTOR = 0.2501593515;
	private static final double Y_FACTOR = 1.6918079178;
	private static final double X_TOLERANCE = 0.01;
	private static final double Y_TOLERANCE = 1E-6;

	private IComplexSignalMeasurement<?> complexSignalMeasurement;
	private List<? extends IComplexSignal> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bruker/bruker1.dx");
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
		assertEquals(4098.3606557377, signal.getX(), X_TOLERANCE);
		assertEquals(-5 * Y_FACTOR, signal.getY(), Y_TOLERANCE);
	}

	@Test
	public void testSecondSignal() {

		IComplexSignal signal = signals.get(1);
		assertEquals(16382 * X_FACTOR, signal.getX(), X_TOLERANCE);
		assertEquals(0, signal.getY(), Y_TOLERANCE);
	}

	@Test
	public void testLastSignal() {

		IComplexSignal signal = signals.get(signals.size() - 1);
		assertEquals(0, signal.getX(), X_TOLERANCE);
		assertEquals(-51 * Y_FACTOR, signal.getY(), Y_TOLERANCE);
	}

	/*
	 * The header claims MAXY= 2420.48754883 and MINY= -75.99340820, which is the raw maximum (4094)
	 * and minimum (-128) divided by YFACTOR instead of multiplied as JCAMP-DX defines it.
	 */
	@Test
	public void testMaximum() {

		assertEquals(4094 * Y_FACTOR, signals.stream().mapToDouble(IComplexSignal::getY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		assertEquals(-128 * Y_FACTOR, signals.stream().mapToDouble(IComplexSignal::getY).min().orElseThrow(), Y_TOLERANCE);
	}
}
