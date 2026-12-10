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
package org.eclipse.chemclipse.ux.extension.xxd.ui.swt;

import org.eclipse.nebula.widgets.opal.rangeslider.RangeSlider;
import org.eclipse.swt.widgets.Composite;

/**
 * A range slider that selects a lower and upper intensity.
 * The slider itself works on a fixed integer resolution which is mapped
 * onto the intensity range, so fractional (e.g. absorbance) and very
 * large abundances are supported as well.
 */
public class IntensityRangeSlider extends RangeSlider {

	private static final int RESOLUTION = 1000;

	private double minimum = 0;
	private double maximum = 0;

	public IntensityRangeSlider(Composite parent, int style) {

		super(parent, style);
		setExtrema(0, RESOLUTION);
		setSelection(0, RESOLUTION);
	}

	/**
	 * Sets the available intensity range and selects all of it.
	 */
	public void setIntensityRange(double minimum, double maximum) {

		this.minimum = minimum;
		this.maximum = maximum;
		setSelection(0, RESOLUTION);
		setEnabled(maximum > minimum);
	}

	public double getLowerIntensity() {

		return toIntensity(getLowerValue());
	}

	public double getUpperIntensity() {

		return toIntensity(getUpperValue());
	}

	private double toIntensity(int value) {

		return minimum + (maximum - minimum) * value / RESOLUTION;
	}
}
