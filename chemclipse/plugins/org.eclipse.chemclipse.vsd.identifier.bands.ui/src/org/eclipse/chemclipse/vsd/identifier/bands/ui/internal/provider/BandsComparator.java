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

import org.eclipse.chemclipse.support.ui.swt.AbstractRecordTableComparator;
import org.eclipse.chemclipse.vsd.identifier.bands.model.Band;
import org.eclipse.jface.viewers.Viewer;

public class BandsComparator extends AbstractRecordTableComparator {

	@Override
	public int compare(Viewer viewer, Object e1, Object e2) {

		int sortOrder = 0;
		if(e1 instanceof Band band1 && e2 instanceof Band band2) {
			switch(getPropertyIndex()) {
				case 0:
					sortOrder = Double.compare(band2.getStart(), band1.getStart());
					break;
				case 1:
					sortOrder = Double.compare(band2.getStop(), band1.getStop());
					break;
				case 2:
					sortOrder = band2.getLabel().compareTo(band1.getLabel());
					break;
				default:
					break;
			}
		}

		if(getDirection() == ASCENDING) {
			sortOrder = -sortOrder;
		}

		return sortOrder;
	}
}
