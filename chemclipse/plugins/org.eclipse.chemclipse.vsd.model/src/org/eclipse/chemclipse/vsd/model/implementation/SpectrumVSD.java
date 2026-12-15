/*******************************************************************************
 * Copyright (c) 2018, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 *******************************************************************************/
package org.eclipse.chemclipse.vsd.model.implementation;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.chemclipse.model.core.AbstractMeasurementInfo;
import org.eclipse.chemclipse.vsd.model.core.IScanVSD;
import org.eclipse.chemclipse.vsd.model.core.ISpectrumVSD;
import org.eclipse.chemclipse.vsd.model.core.InfraredSpectrumPeak;

public class SpectrumVSD extends AbstractMeasurementInfo implements ISpectrumVSD {

	private static final long serialVersionUID = 118019458936673272L;
	private final IScanVSD scanVSD = new ScanVSD();
	private final List<InfraredSpectrumPeak> peaks = new ArrayList<>();

	@Override
	public IScanVSD getScanVSD() {

		return scanVSD;
	}

	@Override
	public List<InfraredSpectrumPeak> getPeaks() {

		return peaks;
	}

	@Override
	public int hashCode() {

		return scanVSD.hashCode();
	}

	@Override
	public boolean equals(Object obj) {

		return scanVSD.equals(obj);
	}

	@Override
	public String toString() {

		return "SpectrumVSD [rotationAngle=" + scanVSD.getRotationAngle() + "]";
	}
}