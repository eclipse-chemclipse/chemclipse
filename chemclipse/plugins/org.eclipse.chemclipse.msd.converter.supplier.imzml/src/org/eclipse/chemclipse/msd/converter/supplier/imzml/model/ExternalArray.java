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
package org.eclipse.chemclipse.msd.converter.supplier.imzml.model;

import java.io.Serializable;

/**
 * Locates a binary data array in the .ibd file.
 *
 * @param offset
 *            position of the first byte in the .ibd file (IMS:1000102)
 * @param arrayLength
 *            number of values (IMS:1000103)
 * @param encodedLength
 *            number of bytes as stored, possibly compressed (IMS:1000104)
 * @param dataType
 *            the encoding of a single value
 * @param zlibCompressed
 *            true if the bytes are zlib compressed
 */
public record ExternalArray(long offset, int arrayLength, long encodedLength, ExternalDataType dataType, boolean zlibCompressed) implements Serializable {

	/**
	 * Returns the number of bytes to read from the .ibd file.
	 */
	public long getStoredLength() {

		if(encodedLength > 0) {
			return encodedLength;
		}
		return (long)arrayLength * dataType.getBytes();
	}
}
