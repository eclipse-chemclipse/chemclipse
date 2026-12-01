/*******************************************************************************
 * Copyright (c) 2018, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Matthias Mailänder - differentiate transmission vs absorbance
 *******************************************************************************/
package org.eclipse.chemclipse.vsd.model.implementation;

import org.eclipse.chemclipse.vsd.model.core.ISignalInfrared;

/**
 * Stores the quantity that was measured, either the absorbance or the transmittance,
 * and derives the other one from it. Any value is valid, including zero and negative
 * values, which are common in noisy baseline regions.
 */
public class SignalInfrared extends AbstractSignalVSD implements ISignalInfrared {

	private static final long serialVersionUID = -2185164466938627593L;

	private double value;
	private boolean transmittance;

	/**
	 * Creates a signal that was measured as absorbance.
	 */
	public SignalInfrared(double wavenumber, double absorbance) {

		super(wavenumber);
		setAbsorbance(absorbance);
	}

	/**
	 * Creates a signal that was measured as transmittance in percent.
	 */
	public static SignalInfrared fromTransmittance(double wavenumber, double transmittance) {

		SignalInfrared signal = new SignalInfrared(wavenumber, 0);
		signal.setTransmittance(transmittance);
		return signal;
	}

	@Override
	public double getIntensity() {

		return getAbsorbance();
	}

	@Override
	public void setIntensity(double intensity) {

		setAbsorbance(intensity);
	}

	@Override
	public boolean isTransmittance() {

		return transmittance;
	}

	@Override
	public double getTransmittance() {

		if(transmittance) {
			return value;
		}
		return 100 * Math.pow(10, -value);
	}

	@Override
	public void setTransmittance(double transmittance) {

		this.value = transmittance;
		this.transmittance = true;
	}

	@Override
	public double getAbsorbance() {

		if(!transmittance) {
			return value;
		}
		if(value > 0) {
			return 2 - Math.log10(value);
		}
		return Double.NaN;
	}

	@Override
	public void setAbsorbance(double absorbance) {

		this.value = absorbance;
		this.transmittance = false;
	}

	@Override
	public double getY() {

		return value;
	}

	@Override
	public String toString() {

		return "SignalInfrared [wavenumber=" + getWavenumber() + ", " + (transmittance ? "transmittance=" : "absorbance=") + value + "]";
	}
}
