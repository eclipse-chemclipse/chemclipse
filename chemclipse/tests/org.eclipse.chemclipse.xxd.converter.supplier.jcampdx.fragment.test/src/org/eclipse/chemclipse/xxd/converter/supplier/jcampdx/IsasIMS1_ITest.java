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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.time.Instant;
import java.util.List;

import org.eclipse.chemclipse.csd.converter.supplier.jcampdx.converter.ChromatogramImportConverterIMS;
import org.eclipse.chemclipse.csd.converter.supplier.jcampdx.io.ChromatogramReaderIMS;
import org.eclipse.chemclipse.csd.converter.supplier.jcampdx.io.FileContentMatcherIMS;
import org.eclipse.chemclipse.csd.model.core.IChromatogramCSD;
import org.eclipse.chemclipse.model.core.IChromatogramOverview;
import org.eclipse.chemclipse.model.core.IScan;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.io.FileContentMatcherNMR;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.vsd.converter.supplier.jcampdx.io.FileContentMatcherInfraredSpectroscopy;
import org.eclipse.chemclipse.wsd.converter.supplier.jcampdx.io.FileContentMatcherUltravioletVisible;
import org.eclipse.chemclipse.xxd.converter.supplier.jcampdx.io.MagicNumberMatcherAbsorptionSpectroscopy;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * ISAS Dortmund ion mobility spectrum (##DATA TYPE=ION MOBILITY SPECTRUM) of tetrachloroethene (ims_test1.dx)
 * in negative ion mode with a partial discharge ionization source, JCAMP-DX 5.01.
 * The ion current over the drift time is stored as XYDATA in DIF/DUP compressed form, with a Y check value on a line of its own at the end.
 * It is imported as a chromatogram that holds the drift time in µs as retention time in ms.
 * The expected values are taken from the header (NPOINTS, FIRSTX, LASTX, FIRSTY, XFACTOR, YFACTOR).
 */
@TestInstance(Lifecycle.PER_CLASS)
public class IsasIMS1_ITest {

	private static final double Y_FACTOR = 0.1037643E-01;
	private static final int NUMBER_OF_POINTS = 2400;
	private static final double Y_TOLERANCE = 1E-4;
	/*
	 * XFACTOR is 1.83 µs, so the line abscissas deviate from the exact drift time by up to 2 µs.
	 */
	private static final int X_TOLERANCE = 2;

	private final File file = new File("testData/ims_test1.dx");
	private IChromatogramCSD chromatogram;
	private List<IScan> scans;

	@BeforeAll
	public void setUp() {

		IProcessingInfo<IChromatogramCSD> processingInfo = new ChromatogramImportConverterIMS().convert(file, new NullProgressMonitor());
		assertFalse(processingInfo.hasErrorMessages());
		chromatogram = processingInfo.getProcessingResult();
		assertNotNull(chromatogram);
		scans = chromatogram.getScans();
	}

	@Test
	public void testMatchers() {

		assertTrue(new MagicNumberMatcherAbsorptionSpectroscopy().checkFileFormat(file));
		assertTrue(new FileContentMatcherIMS().checkFileFormat(file));
		assertFalse(new FileContentMatcherIMS().checkFileFormat(new File("testData/LABCALC.DX")));
		assertFalse(new FileContentMatcherInfraredSpectroscopy().checkFileFormat(file));
		assertFalse(new FileContentMatcherUltravioletVisible().checkFileFormat(file));
		assertFalse(new FileContentMatcherNMR().checkFileFormat(file));
	}

	@Test
	public void testChromatogram() {

		assertEquals(file, chromatogram.getFile());
		assertEquals(ChromatogramReaderIMS.CONVERTER_ID, chromatogram.getConverterId());
		assertEquals("pA", chromatogram.getIntensityUnit());
	}

	@Test
	public void testHeader() {

		assertEquals("EXAMPLE JCAMP-DX FILE FOR IMS", chromatogram.getDataName());
		assertEquals("ISAS/TE/TE-lang", chromatogram.getInstrument());
		assertEquals(Instant.parse("2000-09-28T13:24:38Z"), chromatogram.getDate().toInstant());
		// the comment behind $$ is dropped
		assertEquals("5.01", chromatogram.getHeaderData("JCAMP-DX"));
		assertEquals("Tetrachloroethene", chromatogram.getHeaderData("NAMES"));
		assertEquals("127-18-4", chromatogram.getHeaderData("CAS REGISTRY NO"));
		assertEquals("NITROGEN", chromatogram.getHeaderData(".DRIFT GAS"));
		assertEquals("NEGATIVE", chromatogram.getHeaderData(".ION POLARITY"));
		assertEquals("-158,-294", chromatogram.getHeaderData(".ELECTRIC FIELD"));
		assertEquals("(K,A)\n(2.38, <tetrachloroethene>)\n(2.27, <tetrachloroethene>)\n(2.06, <tetrachloroethene>)\n(1.83, <tetrachloroethene>)", chromatogram.getHeaderData(".REDUCED MOBILITY"));
	}

	@Test
	public void testScans() {

		assertEquals(NUMBER_OF_POINTS, chromatogram.getNumberOfScans());
		// (LASTX - FIRSTX) / (NPOINTS - 1) = 0.025 ms
		assertEquals(25, chromatogram.getScanInterval());
		assertEquals(0, chromatogram.getScanDelay());
	}

	@Test
	public void testFirstScan() {

		IScan scan = scans.get(0);
		assertEquals(0, scan.getRetentionTime());
		// FIRSTY is written with a stray blank (0. 4491087E+01), the table holds D33 = 433
		assertEquals(4.491087, scan.getTotalSignal(), Y_FACTOR);
		assertEquals(433 * Y_FACTOR, scan.getTotalSignal(), Y_TOLERANCE);
	}

	@Test
	public void testLastScan() {

		// LASTX = 59.975 ms and the Y check value E13 = 513 on the last line
		IScan scan = scans.get(scans.size() - 1);
		assertEquals(59975, scan.getRetentionTime(), X_TOLERANCE);
		assertEquals(513 * Y_FACTOR, scan.getTotalSignal(), Y_TOLERANCE);
	}

	@Test
	public void testDriftTime() {

		for(int i = 0; i < scans.size(); i++) {
			assertEquals(i * 25, scans.get(i).getRetentionTime(), X_TOLERANCE, "scan " + i);
		}
	}

	@Test
	public void testMaximum() {

		// the discharge pulse right after the shutter opens saturates the 16 bit range
		IScan maximum = scans.get(indexOfMaximum(0, scans.size()));
		assertEquals(100, maximum.getRetentionTime(), X_TOLERANCE);
		assertEquals(32767 * Y_FACTOR, maximum.getTotalSignal(), Y_TOLERANCE);
	}

	@Test
	public void testMinimum() {

		// the undershoot of the discharge pulse
		IScan minimum = scans.get(indexOfMinimum());
		assertEquals(425, minimum.getRetentionTime(), X_TOLERANCE);
		assertEquals(-2446 * Y_FACTOR, minimum.getTotalSignal(), Y_TOLERANCE);
	}

	@Test
	public void testIonPeaks() {

		IScan first = scans.get(indexOfMaximum(600, 720));
		assertEquals(16850, first.getRetentionTime(), X_TOLERANCE);
		assertEquals(258.5288, first.getTotalSignal(), 1E-3);
		IScan second = scans.get(indexOfMaximum(720, 760));
		assertEquals(18525, second.getRetentionTime(), X_TOLERANCE);
		assertEquals(87.4837, second.getTotalSignal(), 1E-3);
	}

	@Test
	public void testTargets() {

		// no ##PEAK ASSIGNMENT, the reduced mobilities carry no drift times
		assertTrue(scans.stream().allMatch(scan -> scan.getTargets().isEmpty()));
	}

	@Test
	public void testOverview() {

		IProcessingInfo<IChromatogramOverview> processingInfo = new ChromatogramImportConverterIMS().convertOverview(file, new NullProgressMonitor());
		assertFalse(processingInfo.hasErrorMessages());
		assertEquals(NUMBER_OF_POINTS, processingInfo.getProcessingResult().getNumberOfScans());
	}

	private int indexOfMaximum(int start, int stop) {

		int index = start;
		for(int i = start; i < stop; i++) {
			if(scans.get(i).getTotalSignal() > scans.get(index).getTotalSignal()) {
				index = i;
			}
		}
		return index;
	}

	private int indexOfMinimum() {

		int index = 0;
		for(int i = 0; i < scans.size(); i++) {
			if(scans.get(i).getTotalSignal() < scans.get(index).getTotalSignal()) {
				index = i;
			}
		}
		return index;
	}
}
