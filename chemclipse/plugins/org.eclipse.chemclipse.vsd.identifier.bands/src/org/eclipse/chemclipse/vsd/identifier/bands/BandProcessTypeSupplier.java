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
package org.eclipse.chemclipse.vsd.identifier.bands;

import java.util.Collection;
import java.util.List;

import org.eclipse.chemclipse.processing.DataCategory;
import org.eclipse.chemclipse.processing.core.ICategories;
import org.eclipse.chemclipse.processing.supplier.AbstractProcessSupplier;
import org.eclipse.chemclipse.processing.supplier.IProcessSupplier;
import org.eclipse.chemclipse.processing.supplier.IProcessTypeSupplier;
import org.eclipse.chemclipse.processing.supplier.ProcessExecutionContext;
import org.eclipse.chemclipse.vsd.identifier.bands.core.BandIdentifier;
import org.eclipse.chemclipse.vsd.identifier.bands.settings.BandIdentifierSettings;
import org.eclipse.chemclipse.vsd.model.core.ISpectrumVSD;
import org.eclipse.chemclipse.vsd.model.core.Ordinate;
import org.eclipse.chemclipse.vsd.model.supplier.ISpectrumProcessSupplier;
import org.osgi.service.component.annotations.Component;

@Component(service = {IProcessTypeSupplier.class})
public class BandProcessTypeSupplier implements IProcessTypeSupplier {

	private static final String ID = "org.eclipse.chemclipse.vsd.identifier.bands";
	private static final String NAME = BandIdentifier.IDENTIFIER;
	private static final String DESCRIPTION = "Labels the peaks of a spectrum by a table of wavenumber ranges.";

	@Override
	public String getCategory() {

		return ICategories.PEAK_IDENTIFIER;
	}

	@Override
	public Collection<IProcessSupplier<?>> getProcessorSuppliers() {

		return List.of(new ProcessSupplier(this));
	}

	private static final class ProcessSupplier extends AbstractProcessSupplier<BandIdentifierSettings> implements ISpectrumProcessSupplier<BandIdentifierSettings> {

		public ProcessSupplier(IProcessTypeSupplier parent) {

			super(ID, NAME, DESCRIPTION, BandIdentifierSettings.class, parent, DataCategory.VSD);
		}

		@Override
		public boolean isValidFor(ISpectrumVSD spectrum, Ordinate ordinate) {

			return spectrum != null && !spectrum.getPeaks().isEmpty();
		}

		@Override
		public ISpectrumVSD apply(ISpectrumVSD spectrum, BandIdentifierSettings processSettings, ProcessExecutionContext context) throws InterruptedException {

			BandIdentifierSettings settings = processSettings != null ? processSettings : new BandIdentifierSettings();
			int labeled = BandIdentifier.identify(spectrum.getPeaks(), settings.getBandList());
			context.addInfoMessage(getName(), labeled + " of " + spectrum.getPeaks().size() + " peaks have been labeled.");

			return spectrum;
		}
	}
}
