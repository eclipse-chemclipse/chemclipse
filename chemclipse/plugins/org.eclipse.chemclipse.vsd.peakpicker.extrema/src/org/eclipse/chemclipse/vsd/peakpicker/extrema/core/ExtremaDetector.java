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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.eclipse.chemclipse.vsd.model.core.ISignalVSD;
import org.eclipse.chemclipse.vsd.model.core.Ordinate;
import org.eclipse.chemclipse.vsd.peakpicker.extrema.settings.ExtremaDetectorSettings;

public class ExtremaDetector {

	private ExtremaDetector() {

	}

	/**
	 * Returns the signals that are local extrema in the given ordinate.
	 * The signals have to be sorted by wavenumber. Those without a defined value are skipped.
	 */
	public static List<ISignalVSD> detect(Collection<? extends ISignalVSD> signals, Ordinate ordinate, ExtremumType extremumType, ExtremaDetectorSettings settings) {

		/*
		 * Minima are searched as maxima of the mirrored values.
		 */
		double sign = extremumType == ExtremumType.MINIMA ? -1.0d : 1.0d;
		List<ISignalVSD> candidates = new ArrayList<>(signals.size());
		for(ISignalVSD signal : signals) {
			if(Double.isFinite(ordinate.getValue(signal))) {
				candidates.add(signal);
			}
		}

		int size = candidates.size();
		double[] values = new double[size];
		double minimum = Double.POSITIVE_INFINITY;
		double maximum = Double.NEGATIVE_INFINITY;
		for(int i = 0; i < size; i++) {
			double value = sign * ordinate.getValue(candidates.get(i));
			values[i] = value;
			minimum = Math.min(minimum, value);
			maximum = Math.max(maximum, value);
		}

		List<ISignalVSD> extrema = new ArrayList<>();
		double range = maximum - minimum;
		if(size < 3 || range <= 0.0d) {
			return extrema;
		}

		int halfWindowSize = Math.max(1, settings.getHalfWindowSize());
		double minimumProminence = range * settings.getMinimumProminence() / 100.0d;
		/*
		 * The borders can't be extrema, as only one side is known.
		 */
		for(int i = 1; i < size - 1; i++) {
			if(isLocalMaximum(values, i, halfWindowSize) && calculateProminence(values, i) >= minimumProminence) {
				extrema.add(candidates.get(i));
			}
		}

		return extrema;
	}

	/*
	 * Only the first point of a plateau is accepted.
	 */
	private static boolean isLocalMaximum(double[] values, int index, int halfWindowSize) {

		double value = values[index];
		int start = Math.max(0, index - halfWindowSize);
		int stop = Math.min(values.length - 1, index + halfWindowSize);

		for(int i = start; i < index; i++) {
			if(values[i] >= value) {
				return false;
			}
		}

		for(int i = index + 1; i <= stop; i++) {
			if(values[i] > value) {
				return false;
			}
		}

		return true;
	}

	/*
	 * The height above the higher of the two lowest points
	 * that separate the maximum from the next higher value on each side.
	 */
	private static double calculateProminence(double[] values, int index) {

		double value = values[index];

		double leftBase = value;
		for(int i = index - 1; i >= 0 && values[i] <= value; i--) {
			leftBase = Math.min(leftBase, values[i]);
		}

		double rightBase = value;
		for(int i = index + 1; i < values.length && values[i] <= value; i++) {
			rightBase = Math.min(rightBase, values[i]);
		}

		return value - Math.max(leftBase, rightBase);
	}
}
