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
import java.util.Comparator;
import java.util.List;

import org.eclipse.chemclipse.model.core.IComplexSignal;
import org.eclipse.chemclipse.model.core.IComplexSignalMeasurement;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.converter.ScanImportConverterNMR;
import org.eclipse.chemclipse.nmr.model.core.ISpectrumNMR;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Bruker NMR JCAMP-DX V1.0 exports of a 400 MHz spectrum (OMF/aug07*.dx), five processings of the same acquisition.
 * The XYDATA= (X++(Y..Y)) are uncompressed AFFN with four Y values per line and YFACTOR= 1.
 * The X values in the data lines are point indices from 4095 down to 0, scaled by XFACTOR.
 * The header values FIRSTY, MAXY and MINY match the data.
 */
public class OMFNMR_ITest {

	private static final double X_FACTOR = 0.978366362981751;
	private static final double FIRST_X = 4006.41025641027;
	private static final double X_TOLERANCE = 1E-6;
	private static final double Y_TOLERANCE = 1E-6;

	@ParameterizedTest
	@ValueSource(strings = {"aug07", "aug07b", "aug07c", "aug07d", "aug07e"})
	public void testAxis(String name) {

		List<? extends IComplexSignal> signals = load(name);
		assertEquals(4096, signals.size(), "##NPOINTS");
		assertEquals(FIRST_X, signals.get(0).getX(), X_TOLERANCE, "##FIRSTX");
		assertEquals(4094 * X_FACTOR, signals.get(1).getX(), X_TOLERANCE);
		assertEquals(0, signals.get(signals.size() - 1).getX(), X_TOLERANCE, "##LASTX");
	}

	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = """
			name,   firstY,  lastY,  maxY,      minY,    maxIndex
			aug07,  -22288,  -25148, 525877163, -402667, 1598
			aug07b, -324909, -205968, 363901035, -324909, 542
			aug07c, -322709, -64216, 517611602, -358969, 1159
			aug07d, -21208,  3029,   323012944, -101715, 848
			aug07e, -501497, 79397,  425964699, -501497, 483
			""")
	public void testIntensities(String name, double firstY, double lastY, double maxY, double minY, int maxIndex) {

		List<? extends IComplexSignal> signals = load(name);
		assertEquals(firstY, signals.get(0).getY(), Y_TOLERANCE, "##FIRSTY");
		assertEquals(lastY, signals.get(signals.size() - 1).getY(), Y_TOLERANCE);
		assertEquals(maxY, signals.stream().mapToDouble(IComplexSignal::getY).max().orElseThrow(), Y_TOLERANCE, "##MAXY");
		assertEquals(minY, signals.stream().mapToDouble(IComplexSignal::getY).min().orElseThrow(), Y_TOLERANCE, "##MINY");
		IComplexSignal maximum = signals.stream().max(Comparator.comparingDouble(IComplexSignal::getY)).orElseThrow();
		assertEquals(maxIndex * X_FACTOR, maximum.getX(), X_TOLERANCE);
	}

	private static List<? extends IComplexSignal> load(String name) {

		File file = new File("testData/OMF/" + name + ".dx");
		ScanImportConverterNMR importConverter = new ScanImportConverterNMR();
		IProcessingInfo<ISpectrumNMR> processingInfo = importConverter.convert(file, new NullProgressMonitor());
		ISpectrumNMR spectrumNMR = processingInfo.getProcessingResult();
		assertNotNull(spectrumNMR, "The file could not be imported.");
		IComplexSignalMeasurement<?> complexSignalMeasurement = spectrumNMR.getComplexSignalMeasurements().iterator().next();
		return complexSignalMeasurement.getSignals();
	}
}
