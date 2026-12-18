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

import java.io.File;
import java.util.List;

import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.core.runtime.IProgressMonitor;

/**
 * The mass spectra of a mass spectrometry imaging (MSI) run arranged by their pixel coordinates.
 * The signals are returned row by row, starting with the lowest pixel row.
 * Pixels which have not been measured have a signal of 0.
 */
public interface IMassSpectrumImage {

	String getName();

	File getFile();

	IMassSpectra getMassSpectra();

	/**
	 * @return true if none of the mass spectra has pixel coordinates
	 */
	boolean isEmpty();

	/**
	 * @return the number of pixel columns
	 */
	int getWidth();

	/**
	 * @return the number of pixel rows
	 */
	int getHeight();

	/**
	 * @return the lowest pixel column
	 */
	int getStartX();

	/**
	 * @return the lowest pixel row
	 */
	int getStartY();

	/**
	 * @return the pixel layers in ascending order
	 */
	List<Integer> getLayers();

	/**
	 * @return the mass spectrum or null if the pixel has not been measured
	 */
	IPixelMassSpectrum getPixel(int x, int y, int z);

	/**
	 * Returns the total signal of each pixel of the layer.
	 */
	float[] getTotalSignals(int z);

	/**
	 * Returns the summed abundance of the given m/z range (inclusive) of each pixel of the layer.
	 */
	float[] getIonSignals(int z, double startIon, double stopIon, IProgressMonitor monitor);
}
