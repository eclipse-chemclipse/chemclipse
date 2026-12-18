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
package org.eclipse.chemclipse.msd.model.imaging;

import org.eclipse.chemclipse.msd.model.core.IIon;
import org.eclipse.chemclipse.msd.model.core.IScanMSD;

/**
 * A mass spectrum which has been acquired at a pixel of a mass spectrometry imaging (MSI) run.
 */
public interface IPixelMassSpectrum extends IScanMSD {

	/**
	 * @return the pixel column, starting at 1 or 0 if not specified
	 */
	int getPixelX();

	/**
	 * @return the pixel row, starting at 1 or 0 if not specified
	 */
	int getPixelY();

	/**
	 * @return the pixel layer, starting at 1 or 0 if not specified
	 */
	int getPixelZ();

	void setPixel(int x, int y, int z);

	/**
	 * Returns the summed abundance of the ions in the given m/z range (inclusive).
	 * Implementations which load their ions on demand should override this method,
	 * so that the ions of all pixels don't need to be kept in memory to draw an ion image.
	 */
	default float getIonSignal(double startIon, double stopIon) {

		float signal = 0;
		for(IIon ion : getIons()) {
			double mz = ion.getIon();
			if(mz >= startIon && mz <= stopIon) {
				signal += ion.getAbundance();
			}
		}
		return signal;
	}
}
