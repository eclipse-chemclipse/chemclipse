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
 * Bruker WIN-NMR 1D spectrum (bruker2.dx) with the XYDATA in AFFN form, four values per line.
 * It holds the same kind of spectrum as bruker3.dx, which is PAC compressed.
 * The X values in the data lines are point indices, scaled by XFACTOR.
 * The header claims FIRSTY= 0, which does not match the data.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class BrukerWinNMR2_ITest {

	private static final double X_FACTOR = 0.3677041070;
	private static final double X_TOLERANCE = 0.01;

	private IComplexSignalMeasurement<?> complexSignalMeasurement;
	private List<? extends IComplexSignal> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bruker/bruker2.dx");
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
		assertEquals(6024.0963854790, signal.getX(), X_TOLERANCE);
		assertEquals(42, signal.getY());
	}

	@Test
	public void testSecondSignal() {

		IComplexSignal signal = signals.get(1);
		assertEquals(16382 * X_FACTOR, signal.getX(), X_TOLERANCE);
		assertEquals(284, signal.getY());
	}

	@Test
	public void testLastSignal() {

		IComplexSignal signal = signals.get(signals.size() - 1);
		assertEquals(0, signal.getX(), X_TOLERANCE);
		assertEquals(422, signal.getY());
	}

	@Test
	public void testMaximum() {

		assertEquals(3144217, signals.stream().mapToDouble(IComplexSignal::getY).max().orElseThrow());
	}

	@Test
	public void testMinimum() {

		assertEquals(-7453, signals.stream().mapToDouble(IComplexSignal::getY).min().orElseThrow());
	}
}
