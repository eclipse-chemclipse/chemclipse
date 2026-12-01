/*******************************************************************************
 * Copyright (c) 2023, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Philip Wenig - initial API and implementation
 *******************************************************************************/
package org.eclipse.chemclipse.vsd.model.core;

/**
 * An infrared signal holds one measured quantity, either the absorbance or the transmittance.
 * The other one is derived from it: A = 2 - log10(T), with T in percent.
 * {@link #getY()} returns the measured quantity.
 */
public interface ISignalInfrared extends ISignalVSD {

	/**
	 * Returns true if the signal was measured as transmittance, false if as absorbance.
	 */
	boolean isTransmittance();

	/**
	 * Returns the transmittance in percent, derived from the absorbance if it was measured as such.
	 */
	double getTransmittance();

	/**
	 * Stores the transmittance in percent as the measured quantity.
	 */
	void setTransmittance(double transmittance);

	/**
	 * Returns the decadic absorbance, derived from the transmittance if it was measured as such.
	 * A transmittance of zero or below has no defined absorbance and returns {@link Double#NaN}.
	 */
	double getAbsorbance();

	/**
	 * Stores the absorbance as the measured quantity.
	 */
	void setAbsorbance(double absorbance);
}
