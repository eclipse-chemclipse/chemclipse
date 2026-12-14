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
package org.eclipse.chemclipse.vsd.model.core;

/**
 * The quantity a vibrational spectrum is evaluated or displayed in.
 */
public enum Ordinate {

	TRANSMITTANCE, //
	ABSORBANCE, //
	SCATTERING;

	/**
	 * Returns the value of the signal in this ordinate.
	 * Signals that hold a single quantity only, like Raman, return their intensity.
	 */
	public double getValue(ISignalVSD signal) {

		if(signal instanceof ISignalInfrared signalInfrared) {
			if(this == ABSORBANCE) {
				return signalInfrared.getAbsorbance();
			} else if(this == TRANSMITTANCE) {
				return signalInfrared.getTransmittance();
			}
		}
		return signal.getIntensity();
	}
}
