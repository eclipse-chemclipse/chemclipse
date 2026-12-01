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
package org.eclipse.chemclipse.csd.converter.supplier.jcampdx.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

import org.eclipse.chemclipse.converter.core.AbstractFileContentMatcher;

public class FileContentMatcherIMS extends AbstractFileContentMatcher {

	@Override
	public boolean checkFileFormat(File file) {

		try (BufferedReader bufferedReader = Files.newBufferedReader(file.toPath(), StandardCharsets.ISO_8859_1)) {
			String line;
			for(int i = 0; i < 10 && (line = bufferedReader.readLine()) != null; i++) {
				line = line.trim();
				if(line.startsWith("##DATA TYPE")) {
					return line.toUpperCase(Locale.ROOT).contains(ChromatogramReaderIMS.ION_MOBILITY_SPECTRUM);
				}
			}
		} catch(IOException e) {
			return false;
		}
		return false;
	}
}
