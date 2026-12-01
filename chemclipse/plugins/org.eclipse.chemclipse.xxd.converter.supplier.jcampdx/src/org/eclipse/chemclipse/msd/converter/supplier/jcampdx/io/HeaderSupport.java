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

/**
 * Reads labels of the JCAMP-DX header, which ends where the first data line starts.
 */
class HeaderSupport {

	static final String DATA_TYPE = "##DATA TYPE=";
	static final String DATA_CLASS = "##DATA CLASS=";
	static final String MASS_SPECTRUM = "MASS SPECTRUM";
	static final String NTUPLES = "NTUPLES";

	private static final String HEADER_MARKER = "##";
	private static final String COMMENT_MARKER = "$$";
	private static final int MAX_LINES = 50;

	private HeaderSupport() {

	}

	/**
	 * Returns the trimmed value of the label without a trailing comment
	 * or null if the header does not contain the label.
	 */
	static String getValue(File file, String label) {

		try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {
			String line;
			for(int i = 0; i < MAX_LINES && (line = bufferedReader.readLine()) != null; i++) {
				line = line.trim();
				if(!line.startsWith(HEADER_MARKER)) {
					return null;
				}
				if(line.startsWith(label)) {
					String value = line.substring(label.length());
					if(value.contains(COMMENT_MARKER)) {
						value = value.substring(0, value.indexOf(COMMENT_MARKER));
					}
					return value.trim();
				}
			}
		} catch(IOException e) {
			return null;
		}
		return null;
	}

	static boolean hasValue(File file, String label, String expected) {

		return expected.equalsIgnoreCase(getValue(file, label));
	}
}
