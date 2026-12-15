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
package org.eclipse.chemclipse.vsd.identifier.bands.model;

import java.util.Objects;

/**
 * A wavenumber range in which a vibration is expected, e.g. 1670 - 1780 1/cm for the C=O stretch.
 */
public class Band {

	private double start = 0.0d;
	private double stop = 0.0d;
	private String label = "";

	public Band() {

	}

	public Band(double start, double stop, String label) {

		this.start = start;
		this.stop = stop;
		setLabel(label);
	}

	public double getStart() {

		return start;
	}

	public void setStart(double start) {

		this.start = start;
	}

	public double getStop() {

		return stop;
	}

	public void setStop(double stop) {

		this.stop = stop;
	}

	public String getLabel() {

		return label;
	}

	public void setLabel(String label) {

		this.label = label == null ? "" : label.trim();
	}

	/**
	 * Returns true if the wavenumber is inside of the range, including its borders.
	 * Infrared ranges are often listed from high to low wavenumbers, hence the order of start and stop doesn't matter.
	 */
	public boolean contains(double wavenumber) {

		return wavenumber >= Math.min(start, stop) && wavenumber <= Math.max(start, stop);
	}

	public void copyFrom(Band band) {

		if(band != null) {
			setStart(band.getStart());
			setStop(band.getStop());
			setLabel(band.getLabel());
		}
	}

	@Override
	public int hashCode() {

		return Objects.hash(start, stop, label);
	}

	@Override
	public boolean equals(Object obj) {

		if(this == obj) {
			return true;
		}
		if(obj == null || getClass() != obj.getClass()) {
			return false;
		}
		Band other = (Band)obj;
		return Double.compare(start, other.start) == 0 && Double.compare(stop, other.stop) == 0 && label.equals(other.label);
	}

	@Override
	public String toString() {

		return "Band [start=" + start + ", stop=" + stop + ", label=" + label + "]";
	}
}
