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
package org.eclipse.chemclipse.vsd.identifier.bands.core;

import java.util.Collection;

import org.eclipse.chemclipse.model.identifier.IIdentificationTarget;
import org.eclipse.chemclipse.vsd.identifier.bands.model.Band;
import org.eclipse.chemclipse.vsd.model.core.InfraredSpectrumPeak;

public class BandIdentifier {

	public static final String IDENTIFIER = "Band Identifier";

	private BandIdentifier() {

	}

	/**
	 * Labels each peak with the bands its wavenumber is located in.
	 * A peak gets a target for each matching band, as the ranges of different vibrations overlap.
	 *
	 * @return the number of peaks that have been labeled
	 */
	public static int identify(Collection<InfraredSpectrumPeak> peaks, Collection<Band> bands) {

		int labeled = 0;
		for(InfraredSpectrumPeak peak : peaks) {
			boolean matched = false;
			for(Band band : bands) {
				if(band.contains(peak.getWavenumber()) && !band.getLabel().isEmpty()) {
					/*
					 * The band is a best match, hence its label is preferred to an unknown target.
					 */
					peak.getTargets().add(IIdentificationTarget.createDefaultTarget(band.getLabel(), "", IDENTIFIER));
					matched = true;
				}
			}

			if(matched) {
				labeled++;
			}
		}

		return labeled;
	}
}
