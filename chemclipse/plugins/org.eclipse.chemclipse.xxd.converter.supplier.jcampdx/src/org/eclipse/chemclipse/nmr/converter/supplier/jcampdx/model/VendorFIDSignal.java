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
package org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.model;

import java.io.Serializable;
import java.math.BigDecimal;

import org.eclipse.chemclipse.nmr.model.core.ISignalFID;

public class VendorFIDSignal implements ISignalFID, Serializable {

	private static final long serialVersionUID = 1L;

	private final double time;
	private final double real;
	private final double imaginary;

	/**
	 * @param time
	 *            in seconds
	 */
	public VendorFIDSignal(double time, double real, double imaginary) {

		this.time = time;
		this.real = real;
		this.imaginary = imaginary;
	}

	@Override
	public BigDecimal getSignalTime() {

		return BigDecimal.valueOf(time);
	}

	@Override
	public Number getRealComponent() {

		return real;
	}

	@Override
	public Number getImaginaryComponent() {

		return imaginary;
	}
}
