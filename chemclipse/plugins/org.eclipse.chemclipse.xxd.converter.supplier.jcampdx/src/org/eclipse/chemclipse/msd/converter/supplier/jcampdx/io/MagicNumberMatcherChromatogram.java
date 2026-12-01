/*******************************************************************************
 * Copyright (c) 2016, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Matthias Mailänder - match *.dx mass spectra
 *******************************************************************************/
package org.eclipse.chemclipse.msd.converter.supplier.jcampdx.io;

import java.io.File;

import org.eclipse.chemclipse.converter.core.AbstractMagicNumberMatcher;

public class MagicNumberMatcherChromatogram extends AbstractMagicNumberMatcher {

	@Override
	public boolean checkFileFormat(File file) {

		if(checkFileExtension(file, ".JDX") || checkFileExtension(file, ".JDL")) {
			return true;
		}
		/*
		 * *.dx is shared with FT-IR, UV-Vis and NMR, so the data type decides.
		 * A run of mass spectra is stored as NTUPLES with one page per scan.
		 * A single peak table or a continuous (profile) mass spectrum is no chromatogram.
		 */
		return checkFileExtension(file, ".dx") && HeaderSupport.hasValue(file, HeaderSupport.DATA_TYPE, HeaderSupport.MASS_SPECTRUM) && HeaderSupport.hasValue(file, HeaderSupport.DATA_CLASS, HeaderSupport.NTUPLES);
	}
}
