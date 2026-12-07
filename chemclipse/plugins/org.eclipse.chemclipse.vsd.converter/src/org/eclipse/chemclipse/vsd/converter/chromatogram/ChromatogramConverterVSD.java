/*******************************************************************************
 * Copyright (c) 2023, 2026 Lablicate GmbH.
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
package org.eclipse.chemclipse.vsd.converter.chromatogram;

import org.eclipse.chemclipse.converter.chromatogram.AbstractChromatogramConverter;
import org.eclipse.chemclipse.converter.chromatogram.IChromatogramConverter;
import org.eclipse.chemclipse.processing.DataCategory;
import org.eclipse.chemclipse.vsd.model.core.IChromatogramPeakVSD;
import org.eclipse.chemclipse.vsd.model.core.IChromatogramVSD;

public class ChromatogramConverterVSD extends AbstractChromatogramConverter<IChromatogramPeakVSD, IChromatogramVSD> {

	private static IChromatogramConverter<IChromatogramPeakVSD, IChromatogramVSD> instance = null;

	public ChromatogramConverterVSD() {

		super("org.eclipse.chemclipse.vsd.converter.chromatogramSupplier", IChromatogramVSD.class, DataCategory.VSD);
	}

	public static IChromatogramConverter<IChromatogramPeakVSD, IChromatogramVSD> getInstance() {

		if(instance == null) {
			instance = new ChromatogramConverterVSD();
		}

		return instance;
	}
}
