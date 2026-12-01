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

import org.eclipse.chemclipse.model.identifier.ILibraryInformation;
import org.eclipse.chemclipse.msd.converter.database.DatabaseConverter;
import org.eclipse.chemclipse.msd.converter.supplier.jcampdx.io.FileContentMatcherLibrary;
import org.eclipse.chemclipse.msd.converter.supplier.jcampdx.io.MagicNumberMatcherChromatogram;
import org.eclipse.chemclipse.msd.converter.supplier.jcampdx.io.MagicNumberMatcherLibrary;
import org.eclipse.chemclipse.msd.model.core.ILibraryMassSpectrum;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.msd.model.core.IScanMSD;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * ISAS single mass spectrum of 2-Chlorphenol as ##DATA CLASS= PEAKTABLE
 * with ##PEAK TABLE= (XY..XY), one pair per line.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class IsasMS1_ITest {

	private final File file = new File("testData/ISAS_MS1.DX");
	private IMassSpectra massSpectra;

	@BeforeAll
	public void setUp() {

		IProcessingInfo<IMassSpectra> processingInfo = DatabaseConverter.convert(file, new NullProgressMonitor());
		massSpectra = processingInfo.getProcessingResult();
	}

	@Test
	public void testMatchers() {

		assertTrue(new MagicNumberMatcherLibrary().checkFileFormat(file));
		assertTrue(new FileContentMatcherLibrary().checkFileFormat(file));
		assertFalse(new MagicNumberMatcherChromatogram().checkFileFormat(file));
	}

	@Test
	public void testLoading() {

		assertNotNull(massSpectra);
		assertEquals(1, massSpectra.size());
	}

	@Test
	public void testIons() {

		IScanMSD massSpectrum = massSpectra.getMassSpectrum(1);
		assertEquals(26, massSpectrum.getNumberOfIons());
		assertEquals(50.0d, massSpectrum.getLowestIon().getIon());
		assertEquals(5.84f, massSpectrum.getLowestIon().getAbundance());
		assertEquals(131.0d, massSpectrum.getHighestIon().getIon());
		assertEquals(2.13f, massSpectrum.getHighestIon().getAbundance());
	}

	@Test
	public void testBasePeak() {

		IScanMSD massSpectrum = massSpectra.getMassSpectrum(1);
		assertEquals(128.0d, massSpectrum.getHighestAbundance().getIon());
		assertEquals(100.0f, massSpectrum.getHighestAbundance().getAbundance());
	}

	@Test
	public void testLibraryInformation() {

		ILibraryMassSpectrum libraryMassSpectrum = (ILibraryMassSpectrum)massSpectra.getMassSpectrum(1);
		ILibraryInformation libraryInformation = libraryMassSpectrum.getLibraryInformation();
		assertEquals("2-Chlorphenol", libraryInformation.getName());
		assertEquals(0, massSpectra.getMassSpectrum(1).getRetentionTime());
	}
}
