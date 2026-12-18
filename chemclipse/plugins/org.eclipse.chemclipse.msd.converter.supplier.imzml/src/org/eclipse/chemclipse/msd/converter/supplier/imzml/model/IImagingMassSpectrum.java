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
package org.eclipse.chemclipse.msd.converter.supplier.imzml.model;

import java.io.File;

import org.eclipse.chemclipse.msd.model.core.IMassSpectrumProxy;
import org.eclipse.chemclipse.msd.model.core.IStandaloneMassSpectrum;

/**
 * A mass spectrum of a single pixel of a mass spectrometry imaging (MSI) run.
 * The ions are read from the .ibd file when they are needed.
 */
public interface IImagingMassSpectrum extends IStandaloneMassSpectrum, IMassSpectrumProxy {

	/**
	 * @return the pixel column, starting at 1 (IMS:1000050)
	 */
	int getPixelX();

	/**
	 * @return the pixel row, starting at 1 (IMS:1000051)
	 */
	int getPixelY();

	/**
	 * @return the pixel layer, starting at 1 or 0 if not specified (IMS:1000052)
	 */
	int getPixelZ();

	void setPixel(int x, int y, int z);

	/**
	 * @return the .ibd file which holds the ions
	 */
	File getBinaryDataFile();

	boolean isLoaded();
}
