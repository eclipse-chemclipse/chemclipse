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

import org.eclipse.chemclipse.model.identifier.ILibraryInformation;
import org.eclipse.chemclipse.msd.converter.database.DatabaseConverter;
import org.eclipse.chemclipse.msd.converter.supplier.jcampdx.io.FileContentMatcherLibrary;
import org.eclipse.chemclipse.msd.model.core.ILibraryMassSpectrum;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.msd.model.core.IScanMSD;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Single mass spectra (OMF/cpd01.jdx to cpd22.jdx) with nominal masses
 * in ##XYDATA= (XY..XY) form, several comma separated pairs per line.
 * Each is normalized to a base peak of 9945. The CAS name and molecular formula are empty,
 * the CAS registry number is 0000 and the molecular weight is 0.
 * cpd12.jdx and cpd13.jdx hold the same data.
 */
public class OMFMassSpectra_ITest {

	private static final float BASE_PEAK_ABUNDANCE = 9945.0f;

	@ParameterizedTest
	@ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22})
	public void testLibraryInformation(int compound) {

		File file = getFile(compound);
		assertTrue(new FileContentMatcherLibrary().checkFileFormat(file));
		IMassSpectra massSpectra = load(file);
		assertEquals(1, massSpectra.size());
		ILibraryMassSpectrum libraryMassSpectrum = (ILibraryMassSpectrum)massSpectra.getMassSpectrum(1);
		ILibraryInformation libraryInformation = libraryMassSpectrum.getLibraryInformation();
		assertEquals(String.format("CPD%02d entry 1", compound), libraryInformation.getName());
		assertEquals("0000", libraryInformation.getCasNumber());
		assertEquals(0, libraryInformation.getMolWeight());
		assertEquals(0, massSpectra.getMassSpectrum(1).getRetentionTime());
	}

	@ParameterizedTest
	@CsvSource(useHeadersInDisplayName = true, textBlock = """
			compound, ions, lowestIon, lowestAbundance, highestIon, highestAbundance, basePeak, totalSignal
			1,        25,   27,        1248,            75,         39,               73,       31512
			2,        35,   26,        1716,            75,         78,               31,       36816
			3,        27,   15,        858,             75,         78,               43,       16380
			4,        50,   12,        78,              74,         39,               44,       48477
			5,        26,   24,        39,              75,         39,               43,       15873
			6,        25,   18,        1287,            75,         273,              28,       58890
			7,        13,   28,        2028,            74,         390,              73,       30030
			8,        21,   15,        2262,            74,         390,              73,       38454
			9,        28,   27,        2457,            75,         39,               44,       27885
			10,       49,   26,        78,              122,        39,               119,      44850
			11,       50,   26,        156,             122,        39,               105,      34944
			12,       50,   18,        312,             138,        156,              91,       28899
			13,       50,   18,        312,             138,        156,              91,       28899
			14,       50,   26,        39,              122,        39,               91,       28392
			15,       47,   2,         39,              88,         39,               43,       19149
			16,       33,   12,        39,              88,         39,               43,       17160
			17,       28,   14,        312,             86,         390,              39,       62361
			18,       50,   14,        117,             88,         39,               41,       41301
			19,       50,   26,        1677,            86,         351,              57,       70629
			20,       24,   12,        195,             76,         624,              43,       25506
			21,       23,   15,        1326,            110,        585,              80,       37518
			22,       50,   26,        117,             157,        78,               139,      36270
			""")
	public void testIons(int compound, int ions, double lowestIon, float lowestAbundance, double highestIon, float highestAbundance, double basePeak, float totalSignal) {

		IScanMSD massSpectrum = load(getFile(compound)).getMassSpectrum(1);
		assertEquals(ions, massSpectrum.getNumberOfIons(), "##NPOINTS");
		assertEquals(lowestIon, massSpectrum.getLowestIon().getIon());
		assertEquals(lowestAbundance, massSpectrum.getLowestIon().getAbundance());
		assertEquals(highestIon, massSpectrum.getHighestIon().getIon());
		assertEquals(highestAbundance, massSpectrum.getHighestIon().getAbundance());
		assertEquals(basePeak, massSpectrum.getHighestAbundance().getIon());
		assertEquals(BASE_PEAK_ABUNDANCE, massSpectrum.getHighestAbundance().getAbundance());
		assertEquals(totalSignal, massSpectrum.getTotalSignal());
	}

	private static File getFile(int compound) {

		return new File(String.format("testData/OMF/cpd%02d.jdx", compound));
	}

	private static IMassSpectra load(File file) {

		IProcessingInfo<IMassSpectra> processingInfo = DatabaseConverter.convert(file, new NullProgressMonitor());
		IMassSpectra massSpectra = processingInfo.getProcessingResult();
		assertNotNull(massSpectra, "The file could not be imported.");
		return massSpectra;
	}
}
