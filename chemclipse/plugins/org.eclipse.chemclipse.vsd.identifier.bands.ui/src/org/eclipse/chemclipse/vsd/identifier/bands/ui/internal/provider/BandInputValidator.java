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
package org.eclipse.chemclipse.vsd.identifier.bands.ui.internal.provider;

import java.util.Collection;

import org.eclipse.chemclipse.vsd.identifier.bands.model.Band;
import org.eclipse.chemclipse.vsd.identifier.bands.util.BandListUtil;
import org.eclipse.jface.dialogs.IInputValidator;

public class BandInputValidator implements IInputValidator {

	private final Collection<Band> bands;

	/**
	 * @param bands
	 *            the bands that already exist
	 */
	public BandInputValidator(Collection<Band> bands) {

		this.bands = bands;
	}

	@Override
	public String isValid(String newText) {

		String message = BandListUtil.validate(newText);
		if(message == null && bands.contains(BandListUtil.parse(newText))) {
			message = "The band already exists.";
		}

		return message;
	}
}
