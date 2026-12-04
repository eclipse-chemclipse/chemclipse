/*******************************************************************************
 * Copyright (c) 2008, 2026 Lablicate GmbH.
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
package org.eclipse.chemclipse.model.support;

import java.util.Objects;

import org.eclipse.chemclipse.numeric.core.IPoint;
import org.eclipse.chemclipse.numeric.equations.Equations;
import org.eclipse.chemclipse.numeric.equations.LinearEquation;

public class TwoPoints implements ITwoPoints {

	private IPoint p1;
	private IPoint p2;

	/**
	 * @throws NullPointerException
	 *             if p1 or p2 is null
	 */
	public TwoPoints(IPoint p1, IPoint p2) {

		this.p1 = Objects.requireNonNull(p1, "The point p1 must not be null."); //$NON-NLS-1$
		this.p2 = Objects.requireNonNull(p2, "The point p2 must not be null."); //$NON-NLS-1$
	}

	@Override
	public LinearEquation getLinearEquation() {

		return Equations.createLinearEquation(p1, p2);
	}

	@Override
	public IPoint getPoint1() {

		return p1;
	}

	@Override
	public IPoint getPoint2() {

		return p2;
	}

	@Override
	public double getSlope() {

		return Equations.calculateSlope(p1, p2);
	}
}
