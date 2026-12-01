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
package org.eclipse.chemclipse.msd.converter.supplier.jcampdx.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import org.eclipse.chemclipse.converter.core.AbstractFileContentMatcher;

/**
 * *.dx is shared with FT-IR, UV-Vis and NMR, so the data type decides.
 * Only centroided (peak) mass spectra are accepted:
 * ##DATA TYPE= CONTINUOUS MASS SPECTRUM (profile data) and LINK are not supported.
 */
public class FileContentMatcherLibrary extends AbstractFileContentMatcher {

	private static final String DATA_TYPE = "##DATA TYPE=";
	private static final String MASS_SPECTRUM = "MASS SPECTRUM";
	private static final String COMMENT_MARKER = "$$";

	@Override
	public boolean checkFileFormat(File file) {

		try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {
			String line;
			for(int i = 0; i < 10 && (line = bufferedReader.readLine()) != null; i++) {
				line = line.trim();
				if(line.startsWith(DATA_TYPE)) {
					String dataType = line.substring(DATA_TYPE.length());
					if(dataType.contains(COMMENT_MARKER)) {
						dataType = dataType.substring(0, dataType.indexOf(COMMENT_MARKER));
					}
					return dataType.trim().equalsIgnoreCase(MASS_SPECTRUM);
				}
			}
		} catch(IOException e) {
			return false;
		}
		return false;
	}
}
