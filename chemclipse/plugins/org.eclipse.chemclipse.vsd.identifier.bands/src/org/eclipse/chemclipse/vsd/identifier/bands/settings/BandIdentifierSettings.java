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
package org.eclipse.chemclipse.vsd.identifier.bands.settings;

import java.util.Collection;
import java.util.List;

import org.eclipse.chemclipse.vsd.identifier.bands.model.Band;
import org.eclipse.chemclipse.vsd.identifier.bands.model.Bands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class BandIdentifierSettings {

	/*
	 * The table is pre-filled with these bands, which are none yet. Each item is:
	 * Start | Stop | Label
	 * The items are separated by a semicolon.
	 */
	public static final String DEFAULT_BANDS = "";

	@JsonProperty(value = "Bands", defaultValue = DEFAULT_BANDS)
	@JsonPropertyDescription(value = "The wavenumber ranges and the labels of the peaks that are located in them: Start | Stop | Label; ...")
	private String bands = DEFAULT_BANDS;

	public String getBands() {

		return bands;
	}

	public void setBands(String bands) {

		this.bands = bands == null ? "" : bands;
	}

	@JsonIgnore
	public List<Band> getBandList() {

		return new Bands(bands);
	}

	@JsonIgnore
	public void setBandList(Collection<Band> bandList) {

		this.bands = Bands.extractBands(bandList);
	}
}
