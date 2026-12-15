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
package org.eclipse.chemclipse.vsd.model.core;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import org.eclipse.chemclipse.model.core.ITargetSupplier;
import org.eclipse.chemclipse.model.identifier.IIdentificationTarget;

/**
 * A band of a vibrational spectrum, which is located at one of its signals and can be identified.
 */
public class InfraredSpectrumPeak implements ITargetSupplier, Serializable {

	private static final long serialVersionUID = 6410573358021972745L;

	private final ISignalVSD signal;
	private final Set<IIdentificationTarget> targets = new HashSet<>();

	public InfraredSpectrumPeak(ISignalVSD signal) {

		this.signal = Objects.requireNonNull(signal);
	}

	/**
	 * Returns the signal at the position of the band.
	 */
	public ISignalVSD getSignal() {

		return signal;
	}

	public double getWavenumber() {

		return signal.getWavenumber();
	}

	@Override
	public Set<IIdentificationTarget> getTargets() {

		return targets;
	}

	@Override
	public String toString() {

		return "InfraredSpectrumPeak [wavenumber=" + signal.getWavenumber() + ", targets=" + targets.size() + "]";
	}
}
