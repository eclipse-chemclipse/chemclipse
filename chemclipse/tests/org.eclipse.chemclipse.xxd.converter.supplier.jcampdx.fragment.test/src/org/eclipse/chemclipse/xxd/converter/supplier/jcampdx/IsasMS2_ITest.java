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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.File;

import org.eclipse.chemclipse.msd.converter.database.DatabaseConverter;
import org.eclipse.chemclipse.msd.converter.supplier.jcampdx.io.FileContentMatcherLibrary;
import org.eclipse.chemclipse.msd.converter.supplier.jcampdx.io.MagicNumberMatcherChromatogram;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.Test;

/**
 * ISAS continuous (profile) mass spectrum of PFK from a magnetic sector instrument
 * as ##XYDATA=(X++(Y..Y)) in DIF/DUP compressed form with the scan time in seconds as X.
 * 
 * SCAN_RATE is missing. No idea how to calculate m/z.
 */
public class IsasMS2_ITest {

	private final File file = new File("testData/ISAS_MS2.DX");

	@Test
	public void testMatchers() {

		assertFalse(new FileContentMatcherLibrary().checkFileFormat(file));
		assertFalse(new MagicNumberMatcherChromatogram().checkFileFormat(file));
	}

	@Test
	public void testImport() {

		IProcessingInfo<IMassSpectra> processingInfo = DatabaseConverter.convert(file, new NullProgressMonitor());
		assertNotNull(processingInfo);
		assertNull(processingInfo.getProcessingResult());
	}
}
