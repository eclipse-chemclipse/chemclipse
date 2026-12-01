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
import org.eclipse.chemclipse.csd.converter.supplier.jcampdx.io.FileContentMatcherIMS;
import org.eclipse.chemclipse.csd.model.core.IChromatogramCSD;
import org.eclipse.chemclipse.model.core.IScan;
import org.eclipse.chemclipse.model.identifier.IIdentificationTarget;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.io.FileContentMatcherNMR;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.vsd.converter.supplier.jcampdx.io.FileContentMatcherInfraredSpectroscopy;
import org.eclipse.chemclipse.wsd.converter.supplier.jcampdx.io.FileContentMatcherUltravioletVisible;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * ISAS Dortmund ion mobility spectrum (##DATA TYPE=ION MOBILITY SPECTRUM) of acetone and pentane (imsdemo.dx)
 * in positive ion mode with a UV lamp ionization source, JCAMP-DX 5.01.
 * The ion current is recorded with an inverted sign, so the peaks point downwards.
 * The file is ISO-8859-1 encoded (µg/L) and carries a CHIME ##PEAK ASSIGNMENT table before the XYDATA,
 * which is stored in DIF/DUP compressed form with a Y check value on a line of its own at the end.
 * It is imported as a chromatogram that holds the drift time in µs as retention time in ms.
 * The expected values are taken from the header (NPOINTS, FIRSTX, LASTX, FIRSTY, MAXY, MINY, XFACTOR, YFACTOR).
 */
@TestInstance(Lifecycle.PER_CLASS)
public class IsasIMS2_ITest {

	private static final double Y_FACTOR = 0.1232587E-02;
	private static final int NUMBER_OF_POINTS = 1000;
	/*
	 * 66.6 ms / 999 = 66.67 µs
	 */
	private static final double DELTA_X = 66600.0 / (NUMBER_OF_POINTS - 1);
	private static final double Y_TOLERANCE = 1E-4;
	/*
	 * XFACTOR is 2.03 µs, so the line abscissas deviate from the exact drift time by up to 2 µs, plus rounding to whole µs.
	 */
	private static final int X_TOLERANCE = 3;
	/*
	 * ##PEAK ASSIGNMENT= (XYWA) with a peak width of 1.60 ms
	 */
	private static final double PENTANE_DRIFT_TIME = 20310;
	private static final double ACETONE_DRIFT_TIME = 24500;
	private static final double PEAK_WIDTH = 1600;

	private final File file = new File("testData/imsdemo.dx");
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

		assertTrue(new FileContentMatcherIMS().checkFileFormat(file));
		assertFalse(new FileContentMatcherInfraredSpectroscopy().checkFileFormat(file));
		assertFalse(new FileContentMatcherUltravioletVisible().checkFileFormat(file));
		assertFalse(new FileContentMatcherNMR().checkFileFormat(file));
	}

	@Test
	public void testChromatogram() {

		assertEquals("pA", chromatogram.getIntensityUnit());
	}

	@Test
	public void testHeader() {

		assertEquals("Example Ion Mobility Spectrum (Acetone, Pentane)", chromatogram.getDataName());
		assertEquals("ISAS/UV/UV-lang", chromatogram.getInstrument());
		assertEquals(Instant.parse("2001-02-14T14:15:42Z"), chromatogram.getDate().toInstant());
		assertEquals("Acetone\nPentane", chromatogram.getHeaderData("NAMES"));
		assertEquals("67-64-1\n109-66-0", chromatogram.getHeaderData("CAS REGISTRY NO"));
		// Latin-1
		assertEquals("(NCU)\n(Acetone,570,µg/L)\n(Pentane,2.13,mg/L)", chromatogram.getHeaderData("CONCENTRATIONS"));
		assertEquals("UV Lamp:10.6 eV,off-axis", chromatogram.getHeaderData(".IONIZATION SOURCE"));
		assertEquals("POSITIVE", chromatogram.getHeaderData(".ION POLARITY"));
		assertEquals("(KA)\n(1.73,<acetone>)\n(1.44,<pentane>)", chromatogram.getHeaderData(".REDUCED MOBILITY"));
		assertEquals("CHIME", chromatogram.getHeaderData("$ASSIGNMENT TYPE"));
		assertTrue(chromatogram.getHeaderData("PEAK ASSIGNMENT").startsWith("(XYWA)\n20.31,-1,1.60, <load \"pentane.mol\";"));
	}

	@Test
	public void testScans() {

		assertEquals(NUMBER_OF_POINTS, chromatogram.getNumberOfScans());
		// 66.67 µs, rounded to whole µs
		assertEquals(67, chromatogram.getScanInterval());
	}

	@Test
	public void testFirstScan() {

		IScan scan = scans.get(0);
		assertEquals(0, scan.getRetentionTime());
		assertEquals(0.04882813, scan.getTotalSignal(), Y_FACTOR);
		assertEquals(40 * Y_FACTOR, scan.getTotalSignal(), Y_TOLERANCE);
	}

	@Test
	public void testLastScan() {

		// LASTX = 66.6 ms and the Y check value A15 = 115 on the last line
		IScan scan = scans.get(scans.size() - 1);
		assertEquals(66600, scan.getRetentionTime(), X_TOLERANCE);
		assertEquals(115 * Y_FACTOR, scan.getTotalSignal(), Y_TOLERANCE);
	}

	@Test
	public void testDriftTime() {

		for(int i = 0; i < scans.size(); i++) {
			assertEquals(i * DELTA_X, scans.get(i).getRetentionTime(), X_TOLERANCE, "scan " + i);
		}
	}

	@Test
	public void testMaximum() {

		int index = indexOfMaximum();
		assertEquals(16, index);
		assertEquals(6.345215, scans.get(index).getTotalSignal(), Y_FACTOR);
	}

	@Test
	public void testMinimum() {

		// the strongest peak saturates the 16 bit range
		int index = indexOfMinimum(0, Integer.MAX_VALUE);
		assertEquals(302, index);
		assertEquals(-40.38818, scans.get(index).getTotalSignal(), Y_FACTOR);
		assertEquals(-32767 * Y_FACTOR, scans.get(index).getTotalSignal(), Y_TOLERANCE);
	}

	@Test
	public void testPeakAssignments() {

		int pentane = indexOfMinimum(PENTANE_DRIFT_TIME - PEAK_WIDTH / 2, PENTANE_DRIFT_TIME + PEAK_WIDTH / 2);
		assertEquals(302, pentane);
		assertEquals(-40.38818, scans.get(pentane).getTotalSignal(), Y_FACTOR);
		int acetone = indexOfMinimum(ACETONE_DRIFT_TIME - PEAK_WIDTH / 2, ACETONE_DRIFT_TIME + PEAK_WIDTH / 2);
		assertEquals(361, acetone);
		assertEquals(-26.7890, scans.get(acetone).getTotalSignal(), 1E-3);
	}

	@Test
	public void testTargets() {

		// the third assignment at 36 ms ("no data.mol") is a placeholder
		assertEquals(2, scans.stream().mapToInt(scan -> scan.getTargets().size()).sum());
		/*
		 * The names are taken as stated, although the reduced mobilities
		 * (acetone 1.73, pentane 1.44) suggest that acetone arrives first.
		 */
		assertTarget("pentane", scans.get(302));
		assertTarget("acetone", scans.get(361));
	}

	private void assertTarget(String name, IScan scan) {

		assertEquals(1, scan.getTargets().size());
		IIdentificationTarget target = scan.getTargets().iterator().next();
		assertEquals(name, target.getLibraryInformation().getName());
		assertEquals("JCAMP-DX Peak Assignment", target.getIdentifier());
	}

	private int indexOfMaximum() {

		int index = 0;
		for(int i = 0; i < scans.size(); i++) {
			if(scans.get(i).getTotalSignal() > scans.get(index).getTotalSignal()) {
				index = i;
			}
		}
		return index;
	}

	/**
	 * @return the index of the lowest scan with a retention time between start and stop
	 */
	private int indexOfMinimum(double start, double stop) {

		int index = -1;
		for(int i = 0; i < scans.size(); i++) {
			IScan scan = scans.get(i);
			if(scan.getRetentionTime() >= start && scan.getRetentionTime() <= stop) {
				if(index < 0 || scan.getTotalSignal() < scans.get(index).getTotalSignal()) {
					index = i;
				}
			}
		}
		return index;
	}
}
