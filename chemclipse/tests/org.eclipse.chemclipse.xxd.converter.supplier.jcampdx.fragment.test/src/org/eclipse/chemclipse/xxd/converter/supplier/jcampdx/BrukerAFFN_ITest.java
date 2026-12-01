/*******************************************************************************
 * Copyright (c) 2025, 2026 Lablicate GmbH.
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

// ASCII free format numeric
@TestInstance(Lifecycle.PER_CLASS)
public class BrukerAFFN_ITest {

	private IComplexSignalMeasurement<?> complexSignalMeasurement;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bruker/BRUKAFFN.DX");
		ScanImportConverterNMR importConverter = new ScanImportConverterNMR();
		IProcessingInfo<ISpectrumNMR> processingInfo = importConverter.convert(file, new NullProgressMonitor());
		complexSignalMeasurement = processingInfo.getProcessingResult().getComplexSignalMeasurements().iterator().next();
	}

	@Test
	public void testLoading() {

		assertNotNull(complexSignalMeasurement);
	}

	@Test
	public void testSignals() {

		assertEquals(16384, complexSignalMeasurement.getSignals().size());
	}

	@Test
	public void testFirstSignal() {

		IComplexSignal signal = complexSignalMeasurement.getSignals().get(0);
		assertEquals(24038.5, signal.getX(), 0.01);
		assertEquals(2259260, signal.getY());
	}

	@Test
	public void testNegativeSignal() {

		IComplexSignal signal = complexSignalMeasurement.getSignals().get(1);
		assertEquals(24038.5 - 1.46728315937252, signal.getX(), 0.01);
		assertEquals(-5242968, signal.getY());
	}

	@Test
	public void testLastSignal() {

		List<? extends IComplexSignal> signals = complexSignalMeasurement.getSignals();
		IComplexSignal signal = signals.get(signals.size() - 1);
		assertEquals(0, signal.getX(), 0.01);
		assertEquals(1505988, signal.getY());
	}
}
