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

import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.converter.ScanImportConverterNMR;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.io.FileContentMatcherNMR;
import org.eclipse.chemclipse.nmr.model.core.ISpectrumNMR;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.Test;

/**
 * ISAS compound file (##DATA TYPE= LINK) with a JCAMP-CS structure block
 * and a 13C NMR PEAK ASSIGNMENTS (XYMA) block in PPM.
 * Neither LINK blocks nor peak assignments are supported yet,
 * so the file has to be rejected instead of being read as a spectrum.
 */
public class IsasCDX_ITest {

	private final File file = new File("testData/ISAS_CDX.DX");

	@Test
	public void testFileContentMatcher() {

		assertFalse(new FileContentMatcherNMR().checkFileFormat(file));
	}

	@Test
	public void testImport() {

		ScanImportConverterNMR importConverter = new ScanImportConverterNMR();
		IProcessingInfo<ISpectrumNMR> processingInfo = importConverter.convert(file, new NullProgressMonitor());
		assertNotNull(processingInfo);
		assertNull(processingInfo.getProcessingResult()); // TODO
	}
}
