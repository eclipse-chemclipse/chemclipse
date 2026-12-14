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
package org.eclipse.chemclipse.vsd.peakpicker.extrema.settings;

import org.eclipse.chemclipse.support.settings.FloatSettingsProperty;
import org.eclipse.chemclipse.support.settings.IntSettingsProperty;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class ExtremaDetectorSettings {

	@JsonProperty(value = "Half Window Size", defaultValue = "5")
	@JsonPropertyDescription(value = "The number of data points on each side that an extremum has to stand out from.")
	@IntSettingsProperty(minValue = 1)
	private int halfWindowSize = 5;

	@JsonProperty(value = "Minimum Prominence [%]", defaultValue = "2")
	@JsonPropertyDescription(value = "How far an extremum has to stand out from its surroundings, relative to the intensity range of the spectrum.")
	@FloatSettingsProperty(minValue = 0.0f, maxValue = 100.0f, step = 0.1f)
	private float minimumProminence = 2.0f;

	public int getHalfWindowSize() {

		return halfWindowSize;
	}

	public void setHalfWindowSize(int halfWindowSize) {

		this.halfWindowSize = halfWindowSize;
	}

	public float getMinimumProminence() {

		return minimumProminence;
	}

	public void setMinimumProminence(float minimumProminence) {

		this.minimumProminence = minimumProminence;
	}
}
