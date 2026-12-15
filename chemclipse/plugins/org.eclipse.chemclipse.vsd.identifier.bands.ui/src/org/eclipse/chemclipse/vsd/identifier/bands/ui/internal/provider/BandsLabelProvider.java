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

import org.eclipse.chemclipse.support.ui.provider.AbstractChemClipseLabelProvider;
import org.eclipse.chemclipse.vsd.identifier.bands.model.Band;
import org.eclipse.chemclipse.vsd.identifier.bands.util.BandListUtil;
import org.eclipse.swt.graphics.Image;

public class BandsLabelProvider extends AbstractChemClipseLabelProvider {

	public static final String START = "Start";
	public static final String STOP = "Stop";
	public static final String LABEL = "Label";

	public static final String[] TITLES = { //
			START, //
			STOP, //
			LABEL //
	};

	public static final int[] BOUNDS = { //
			120, //
			120, //
			300 //
	};

	@Override
	public Image getColumnImage(Object element, int columnIndex) {

		return null;
	}

	@Override
	public String getColumnText(Object element, int columnIndex) {

		String text = "";
		if(element instanceof Band band) {
			switch(columnIndex) {
				case 0:
					text = BandListUtil.format(band.getStart());
					break;
				case 1:
					text = BandListUtil.format(band.getStop());
					break;
				case 2:
					text = band.getLabel();
					break;
				default:
					break;
			}
		}

		return text;
	}
}
