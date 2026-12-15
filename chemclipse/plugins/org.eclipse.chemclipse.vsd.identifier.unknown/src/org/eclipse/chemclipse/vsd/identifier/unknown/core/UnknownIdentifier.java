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
package org.eclipse.chemclipse.vsd.identifier.unknown.core;

import java.text.DecimalFormat;
import java.util.Collection;

import org.eclipse.chemclipse.model.identifier.IComparisonResult;
import org.eclipse.chemclipse.model.identifier.IIdentificationTarget;
import org.eclipse.chemclipse.model.identifier.ILibraryInformation;
import org.eclipse.chemclipse.model.identifier.LibraryInformation;
import org.eclipse.chemclipse.model.implementation.IdentificationTarget;
import org.eclipse.chemclipse.model.support.LimitSupport;
import org.eclipse.chemclipse.model.targets.UnknownTargetBuilder;
import org.eclipse.chemclipse.support.text.ValueFormat;
import org.eclipse.chemclipse.vsd.identifier.unknown.settings.UnknownTargetSettings;
import org.eclipse.chemclipse.vsd.model.core.InfraredSpectrumPeak;

public class UnknownIdentifier {

	public static final String IDENTIFIER = "Unknown Target";

	private UnknownIdentifier() {

	}

	/**
	 * Marks the peaks as unknown. The target is named by the wavenumber of the peak, e.g. 1716.
	 * Peaks that already have a target with a match factor at or above the limit are skipped.
	 *
	 * @return the number of peaks that have been marked
	 */
	public static int identify(Collection<InfraredSpectrumPeak> peaks, UnknownTargetSettings settings) {

		DecimalFormat decimalFormat = ValueFormat.getDecimalFormatEnglish("0");
		int marked = 0;
		for(InfraredSpectrumPeak peak : peaks) {
			if(LimitSupport.doIdentify(peak.getTargets(), settings.getLimitMatchFactor())) {
				ILibraryInformation libraryInformation = new LibraryInformation();
				libraryInformation.setName(decimalFormat.format(peak.getWavenumber()));
				IComparisonResult comparisonResult = UnknownTargetBuilder.getComparisonResultUnknown(settings.getMatchQuality());
				IIdentificationTarget identificationTarget = new IdentificationTarget(libraryInformation, comparisonResult, IDENTIFIER);
				peak.getTargets().add(identificationTarget);
				marked++;
			}
		}

		return marked;
	}
}
