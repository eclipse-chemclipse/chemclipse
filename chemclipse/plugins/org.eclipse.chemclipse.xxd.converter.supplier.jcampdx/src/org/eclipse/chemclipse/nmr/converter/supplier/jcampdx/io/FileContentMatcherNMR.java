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
package org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import org.eclipse.chemclipse.converter.core.AbstractFileContentMatcher;

public class FileContentMatcherNMR extends AbstractFileContentMatcher {

	@Override
	public boolean checkFileFormat(File file) {

		try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {
			String line;
			for(int i = 0; i < 10 && (line = bufferedReader.readLine()) != null; i++) {
				line = line.trim();
				if(line.startsWith("##DATA TYPE")) {
					String dataType = line.toUpperCase();
					return dataType.contains("NMR SPECTRUM") || dataType.contains("NMR FID");
				}
			}
		} catch(IOException e) {
			return false;
		}
		return false;
	}
}
