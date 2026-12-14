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
package org.eclipse.chemclipse.vsd.peakpicker.extrema.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.TreeSet;

import org.eclipse.chemclipse.vsd.model.core.ISignalVSD;
import org.eclipse.chemclipse.vsd.model.core.Ordinate;
import org.eclipse.chemclipse.vsd.model.implementation.SignalInfrared;
import org.eclipse.chemclipse.vsd.model.implementation.SignalRaman;
import org.eclipse.chemclipse.vsd.peakpicker.extrema.settings.ExtremaDetectorSettings;
import org.junit.jupiter.api.Test;

public class ExtremaDetector_1_Test {

	@Test
	public void testMaximaAbsorbance() {

		List<ISignalVSD> extrema = ExtremaDetector.detect(createInfraredSignals(), Ordinate.ABSORBANCE, ExtremumType.MAXIMA, new ExtremaDetectorSettings());
		assertEquals(List.of(1000.0d, 1600.0d, 2900.0d), getWavenumbers(extrema));
	}

	@Test
	public void testMinimaTransmittance() {

		List<ISignalVSD> extrema = ExtremaDetector.detect(createInfraredSignals(), Ordinate.TRANSMITTANCE, ExtremumType.MINIMA, new ExtremaDetectorSettings());
		assertEquals(List.of(1000.0d, 1600.0d, 2900.0d), getWavenumbers(extrema));
	}

	@Test
	public void testMinimaAbsorbance() {

		/*
		 * The two valleys between the three bands.
		 */
		List<Double> wavenumbers = getWavenumbers(ExtremaDetector.detect(createInfraredSignals(), Ordinate.ABSORBANCE, ExtremumType.MINIMA, new ExtremaDetectorSettings()));
		assertEquals(2, wavenumbers.size());
		assertTrue(wavenumbers.get(0) > 1000.0d && wavenumbers.get(0) < 1600.0d);
		assertTrue(wavenumbers.get(1) > 1600.0d && wavenumbers.get(1) < 2900.0d);
	}

	@Test
	public void testMinimumProminence() {

		ExtremaDetectorSettings settings = new ExtremaDetectorSettings();
		settings.setMinimumProminence(10.0f);
		List<ISignalVSD> extrema = ExtremaDetector.detect(createInfraredSignals(), Ordinate.ABSORBANCE, ExtremumType.MAXIMA, settings);
		assertEquals(List.of(1000.0d, 1600.0d), getWavenumbers(extrema));
	}

	@Test
	public void testUndefinedAbsorbance() {

		/*
		 * A transmittance of zero has no absorbance.
		 */
		TreeSet<ISignalVSD> signals = createInfraredSignals();
		signals.add(SignalInfrared.fromTransmittance(3501.0d, 0.0d));
		List<ISignalVSD> maxima = ExtremaDetector.detect(signals, Ordinate.ABSORBANCE, ExtremumType.MAXIMA, new ExtremaDetectorSettings());
		assertEquals(List.of(1000.0d, 1600.0d, 2900.0d), getWavenumbers(maxima));
		List<ISignalVSD> minima = ExtremaDetector.detect(signals, Ordinate.TRANSMITTANCE, ExtremumType.MINIMA, new ExtremaDetectorSettings());
		assertEquals(List.of(1000.0d, 1600.0d, 2900.0d, 3501.0d), getWavenumbers(minima));
	}

	@Test
	public void testPlateau() {

		ExtremaDetectorSettings settings = new ExtremaDetectorSettings();
		settings.setHalfWindowSize(2);
		List<ISignalVSD> extrema = ExtremaDetector.detect(createRamanSignals(0, 1, 3, 3, 3, 1, 0, 0, 2, 0), Ordinate.SCATTERING, ExtremumType.MAXIMA, settings);
		assertEquals(List.of(102.0d, 108.0d), getWavenumbers(extrema));
	}

	@Test
	public void testHalfWindowSize() {

		ExtremaDetectorSettings settings = new ExtremaDetectorSettings();
		settings.setHalfWindowSize(1);
		List<ISignalVSD> narrow = ExtremaDetector.detect(createRamanSignals(0, 5, 4, 6, 0, 0), Ordinate.SCATTERING, ExtremumType.MAXIMA, settings);
		assertEquals(List.of(101.0d, 103.0d), getWavenumbers(narrow));
		settings.setHalfWindowSize(2);
		List<ISignalVSD> wide = ExtremaDetector.detect(createRamanSignals(0, 5, 4, 6, 0, 0), Ordinate.SCATTERING, ExtremumType.MAXIMA, settings);
		assertEquals(List.of(103.0d), getWavenumbers(wide));
	}

	@Test
	public void testBorders() {

		List<ISignalVSD> extrema = ExtremaDetector.detect(createRamanSignals(5, 1, 0, 1, 5), Ordinate.SCATTERING, ExtremumType.MAXIMA, new ExtremaDetectorSettings());
		assertTrue(extrema.isEmpty());
	}

	@Test
	public void testTooFewSignals() {

		ExtremaDetectorSettings settings = new ExtremaDetectorSettings();
		assertTrue(ExtremaDetector.detect(new TreeSet<>(), Ordinate.ABSORBANCE, ExtremumType.MAXIMA, settings).isEmpty());
		assertTrue(ExtremaDetector.detect(createRamanSignals(1, 2), Ordinate.SCATTERING, ExtremumType.MAXIMA, settings).isEmpty());
		assertTrue(ExtremaDetector.detect(createRamanSignals(1, 1, 1, 1), Ordinate.SCATTERING, ExtremumType.MAXIMA, settings).isEmpty());
	}

	/*
	 * Three bands of decreasing height on a flat baseline.
	 */
	private static TreeSet<ISignalVSD> createInfraredSignals() {

		TreeSet<ISignalVSD> signals = new TreeSet<>();
		for(int wavenumber = 400; wavenumber <= 4000; wavenumber += 2) {
			double absorbance = 0.05d + 1.0d * getBand(wavenumber, 1000, 15) + 0.5d * getBand(wavenumber, 1600, 20) + 0.03d * getBand(wavenumber, 2900, 10);
			signals.add(new SignalInfrared(wavenumber, absorbance));
		}
		return signals;
	}

	private static double getBand(double wavenumber, double center, double width) {

		double distance = wavenumber - center;
		return Math.exp(-distance * distance / (2 * width * width));
	}

	private static TreeSet<ISignalVSD> createRamanSignals(double... scattering) {

		TreeSet<ISignalVSD> signals = new TreeSet<>();
		for(int i = 0; i < scattering.length; i++) {
			signals.add(new SignalRaman(100 + i, scattering[i]));
		}
		return signals;
	}

	private static List<Double> getWavenumbers(List<ISignalVSD> signals) {

		return signals.stream().map(ISignalVSD::getWavenumber).toList();
	}
}
