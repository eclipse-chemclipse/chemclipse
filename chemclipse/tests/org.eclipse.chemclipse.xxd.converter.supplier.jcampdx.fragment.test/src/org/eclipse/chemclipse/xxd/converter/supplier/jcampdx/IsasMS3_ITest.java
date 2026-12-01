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
 * ISAS GC-MS analysis of Phenol, 2-Chlorphenol and o-Kresol as NTUPLES
 * with one ##PAGE= T= per mass spectrum (retention time in seconds)
 * and several semicolon separated pairs per line.
 */
@TestInstance(Lifecycle.PER_CLASS)
public class IsasMS3_ITest {

	private static final String TITLE = "GC-MS analysis of Phenol, 2-Chlorphenol, and o-Kresol";

	private final File file = new File("testData/ISAS_MS3.DX");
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
		assertTrue(new MagicNumberMatcherChromatogram().checkFileFormat(file));
	}

	@Test
	public void testLoading() {

		assertNotNull(massSpectra);
		assertEquals(3, massSpectra.size());
	}

	@Test
	public void testPhenol() {

		IScanMSD massSpectrum = massSpectra.getMassSpectrum(1);
		assertEquals(272000, massSpectrum.getRetentionTime());
		assertEquals(18, massSpectrum.getNumberOfIons());
		assertEquals(50.0d, massSpectrum.getLowestIon().getIon());
		assertEquals(2.52f, massSpectrum.getLowestIon().getAbundance());
		assertEquals(95.0d, massSpectrum.getHighestIon().getIon());
		assertEquals(8.09f, massSpectrum.getHighestIon().getAbundance());
		assertEquals(94.0d, massSpectrum.getHighestAbundance().getIon());
		assertEquals(100.0f, massSpectrum.getHighestAbundance().getAbundance());
		assertEquals(TITLE, ((ILibraryMassSpectrum)massSpectrum).getLibraryInformation().getName());
	}

	@Test
	public void testChlorphenol() {

		IScanMSD massSpectrum = massSpectra.getMassSpectrum(2);
		assertEquals(301000, massSpectrum.getRetentionTime());
		assertEquals(26, massSpectrum.getNumberOfIons());
		assertEquals(50.0d, massSpectrum.getLowestIon().getIon());
		assertEquals(5.84f, massSpectrum.getLowestIon().getAbundance());
		assertEquals(131.0d, massSpectrum.getHighestIon().getIon());
		assertEquals(2.13f, massSpectrum.getHighestIon().getAbundance());
		assertEquals(128.0d, massSpectrum.getHighestAbundance().getIon());
		assertEquals(100.0f, massSpectrum.getHighestAbundance().getAbundance());
		assertEquals(TITLE, ((ILibraryMassSpectrum)massSpectrum).getLibraryInformation().getName());
	}

	@Test
	public void testKresol() {

		IScanMSD massSpectrum = massSpectra.getMassSpectrum(3);
		assertEquals(333000, massSpectrum.getRetentionTime());
		assertEquals(26, massSpectrum.getNumberOfIons());
		assertEquals(50.0d, massSpectrum.getLowestIon().getIon());
		assertEquals(3.93f, massSpectrum.getLowestIon().getAbundance());
		assertEquals(109.0d, massSpectrum.getHighestIon().getIon());
		assertEquals(8.55f, massSpectrum.getHighestIon().getAbundance());
		assertEquals(108.0d, massSpectrum.getHighestAbundance().getIon());
		assertEquals(100.0f, massSpectrum.getHighestAbundance().getAbundance());
		assertEquals(TITLE, ((ILibraryMassSpectrum)massSpectrum).getLibraryInformation().getName());
	}
}
