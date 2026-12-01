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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.List;

import org.eclipse.chemclipse.model.core.IComplexSignal;
import org.eclipse.chemclipse.model.core.IComplexSignalMeasurement;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.converter.ScanImportConverterNMR;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.io.FileContentMatcherNMR;
import org.eclipse.chemclipse.nmr.model.core.ISpectrumNMR;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * ISAS 13C NMR spectrum of ethylbenzene in CDCl3 (JEOL GX 400) with the XYDATA in DIF/DUP compressed form.
 * Every line, the labels included, is indented by a blank and the data type is written in upper case.
 * The expected values are taken from the header (NPOINTS, FIRSTX, LASTX, DELTAX, FIRSTY, MAXY, MINY)
 * and the final checkpoint line.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class IsasTest32_ITest {

	private static final double X_TOLERANCE = 0.01;

	private final File file = new File("testData/TEST32.DX");

	private IComplexSignalMeasurement<?> complexSignalMeasurement;
	private List<? extends IComplexSignal> signals;

	@BeforeAll
	public void setUp() {

		ScanImportConverterNMR importConverter = new ScanImportConverterNMR();
		IProcessingInfo<ISpectrumNMR> processingInfo = importConverter.convert(file, new NullProgressMonitor());
		complexSignalMeasurement = processingInfo.getProcessingResult().getComplexSignalMeasurements().iterator().next();
		signals = complexSignalMeasurement.getSignals();
	}

	@Test
	public void testFileContentMatcher() {

		assertTrue(new FileContentMatcherNMR().checkFileFormat(file));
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
		assertEquals(2259260, signal.getY());
	}

	@Test
	public void testSecondSignal() {

		IComplexSignal signal = signals.get(1);
		assertEquals(24038.5 - 1.467283, signal.getX(), X_TOLERANCE);
		assertEquals(2259260 - 7502228, signal.getY());
	}

	@Test
	public void testLastSignal() {

		IComplexSignal signal = signals.get(signals.size() - 1);
		assertEquals(0, signal.getX(), X_TOLERANCE);
		assertEquals(1505988, signal.getY());
	}

	@Test
	public void testMaximum() {

		assertEquals(972201806, signals.stream().mapToDouble(IComplexSignal::getY).max().orElseThrow());
	}

	@Test
	public void testMinimum() {

		assertEquals(-27593530, signals.stream().mapToDouble(IComplexSignal::getY).min().orElseThrow());
	}
}
