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

/**
 * The binary data types an array in the .ibd file can be encoded with.
 */
public enum ExternalDataType {

	FLOAT32(Float.BYTES), //
	FLOAT64(Double.BYTES), //
	INT32(Integer.BYTES), //
	INT64(Long.BYTES);

	private final int bytes;

	private ExternalDataType(int bytes) {

		this.bytes = bytes;
	}

	public int getBytes() {

		return bytes;
	}

	/**
	 * Returns the data type of the given controlled vocabulary accession
	 * or null if the accession does not describe a data type.
	 */
	public static ExternalDataType fromAccession(String accession) {

		if(accession == null) {
			return null;
		}
		return switch(accession) {
			case "MS:1000521" -> FLOAT32;
			case "MS:1000523" -> FLOAT64;
			case "MS:1000519", "IMS:1000141" -> INT32;
			case "MS:1000522", "IMS:1000142" -> INT64;
			default -> null;
		};
	}
}
