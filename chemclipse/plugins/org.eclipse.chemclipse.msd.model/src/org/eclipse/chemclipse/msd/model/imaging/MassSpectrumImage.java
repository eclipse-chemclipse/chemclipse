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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.msd.model.core.IScanMSD;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.SubMonitor;

public class MassSpectrumImage implements IMassSpectrumImage {

	/**
	 * The pixel coordinates are not validated by the converters.
	 * A corrupt file must not lead to an allocation of several gigabytes.
	 */
	public static final int MAX_PIXELS = 10_000_000;

	private final File file;
	private final IMassSpectra massSpectra;
	private final Map<Integer, IPixelMassSpectrum[]> layers = new TreeMap<>();
	private int startX = 0;
	private int startY = 0;
	private int width = 0;
	private int height = 0;

	/**
	 * Arranges the mass spectra which have pixel coordinates.
	 * If a pixel has been measured more than once, the first mass spectrum is used.
	 *
	 * @throws IllegalArgumentException
	 *             if the image exceeds {@link #MAX_PIXELS} per layer
	 */
	public MassSpectrumImage(File file, IMassSpectra massSpectra) {

		this.file = file;
		this.massSpectra = massSpectra;

		List<IPixelMassSpectrum> pixels = new ArrayList<>();
		int minX = Integer.MAX_VALUE;
		int minY = Integer.MAX_VALUE;
		int maxX = Integer.MIN_VALUE;
		int maxY = Integer.MIN_VALUE;
		for(IScanMSD massSpectrum : massSpectra.getList()) {
			if(massSpectrum instanceof IPixelMassSpectrum pixel && pixel.getPixelX() > 0 && pixel.getPixelY() > 0) {
				pixels.add(pixel);
				minX = Math.min(minX, pixel.getPixelX());
				minY = Math.min(minY, pixel.getPixelY());
				maxX = Math.max(maxX, pixel.getPixelX());
				maxY = Math.max(maxY, pixel.getPixelY());
			}
		}
		if(pixels.isEmpty()) {
			return;
		}

		long columns = (long)maxX - minX + 1;
		long rows = (long)maxY - minY + 1;
		if(columns * rows > MAX_PIXELS) {
			throw new IllegalArgumentException("The image of " + columns + " x " + rows + " pixels is too large.");
		}
		startX = minX;
		startY = minY;
		width = (int)columns;
		height = (int)rows;
		for(IPixelMassSpectrum pixel : pixels) {
			IPixelMassSpectrum[] layer = layers.computeIfAbsent(pixel.getPixelZ(), _ -> new IPixelMassSpectrum[width * height]);
			int index = getIndex(pixel.getPixelX(), pixel.getPixelY());
			if(layer[index] == null) {
				layer[index] = pixel;
			}
		}
	}

	@Override
	public String getName() {

		return massSpectra.getName();
	}

	@Override
	public File getFile() {

		return file;
	}

	@Override
	public IMassSpectra getMassSpectra() {

		return massSpectra;
	}

	@Override
	public boolean isEmpty() {

		return layers.isEmpty();
	}

	@Override
	public int getWidth() {

		return width;
	}

	@Override
	public int getHeight() {

		return height;
	}

	@Override
	public int getStartX() {

		return startX;
	}

	@Override
	public int getStartY() {

		return startY;
	}

	@Override
	public List<Integer> getLayers() {

		return List.copyOf(layers.keySet());
	}

	@Override
	public IPixelMassSpectrum getPixel(int x, int y, int z) {

		IPixelMassSpectrum[] layer = layers.get(z);
		if(layer == null || x < startX || x >= startX + width || y < startY || y >= startY + height) {
			return null;
		}
		return layer[getIndex(x, y)];
	}

	@Override
	public float[] getTotalSignals(int z) {

		float[] signals = new float[width * height];
		IPixelMassSpectrum[] layer = layers.get(z);
		if(layer != null) {
			for(int i = 0; i < layer.length; i++) {
				if(layer[i] != null) {
					signals[i] = layer[i].getTotalSignal();
				}
			}
		}
		return signals;
	}

	@Override
	public float[] getIonSignals(int z, double startIon, double stopIon, IProgressMonitor monitor) {

		float[] signals = new float[width * height];
		IPixelMassSpectrum[] layer = layers.get(z);
		if(layer != null) {
			SubMonitor subMonitor = SubMonitor.convert(monitor, "Extract ion image", layer.length);
			for(int i = 0; i < layer.length; i++) {
				if(layer[i] != null) {
					signals[i] = layer[i].getIonSignal(startIon, stopIon);
				}
				subMonitor.split(1);
			}
		}
		return signals;
	}

	private int getIndex(int x, int y) {

		return (y - startY) * width + (x - startX);
	}
}
