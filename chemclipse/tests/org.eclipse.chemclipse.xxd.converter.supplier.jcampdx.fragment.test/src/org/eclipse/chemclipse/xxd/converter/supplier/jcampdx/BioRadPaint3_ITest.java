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
 * GRAMS export of the yellow topcoat transmittance spectrum in AFFN form (Bio-Rad/paint3.dx).
 * The header repeats ##OWNER and ##ORIGIN and spells ##DATATYPE without a space.
 * The line abscissas are rounded to two decimals.
 * Bio-Rad/paint2.dx holds the same spectrum with a different YFACTOR.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class BioRadPaint3_ITest {

	private static final double Y_FACTOR = 5.9604E-8;
	private static final double X_TOLERANCE = 0.05;
	private static final double Y_TOLERANCE = 1E-9;

	private ISpectrumVSD spectrumVSD;
	private TreeSet<ISignalVSD> signals;

	@BeforeAll
	public void setUp() {

		File file = new File("testData/Bio-Rad/paint3.dx");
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

		assertEquals(1738, signals.size());
	}

	@Test
	public void testFirstSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.first());
		assertTrue(signal.isTransmittance());
		assertEquals(650.052, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(597773760 * Y_FACTOR, signal.getTransmittance(), Y_TOLERANCE);
		// FIRSTY= 35.6307 in paint2.dx
		assertEquals(35.6307, signal.getTransmittance(), 0.01);
	}

	@Test
	public void testLastSignal() {

		ISignalInfrared signal = assertInstanceOf(ISignalInfrared.class, signals.last());
		assertEquals(4000.623, signal.getWavenumber(), X_TOLERANCE);
		assertEquals(1017563392 * Y_FACTOR, signal.getTransmittance(), Y_TOLERANCE);
	}

	@Test
	public void testMaximum() {

		// MAXY= 90.301
		assertEquals(1515013120 * Y_FACTOR, signals.stream().mapToDouble(ISignalVSD::getY).max().orElseThrow(), Y_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		// MINY= 20.097
		assertEquals(337186816 * Y_FACTOR, signals.stream().mapToDouble(ISignalVSD::getY).min().orElseThrow(), Y_TOLERANCE);
	}
}
