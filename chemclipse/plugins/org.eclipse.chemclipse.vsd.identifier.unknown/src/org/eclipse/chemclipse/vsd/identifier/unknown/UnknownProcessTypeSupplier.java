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
package org.eclipse.chemclipse.vsd.identifier.unknown;

import java.util.Collection;
import java.util.List;

import org.eclipse.chemclipse.processing.DataCategory;
import org.eclipse.chemclipse.processing.core.ICategories;
import org.eclipse.chemclipse.processing.supplier.AbstractProcessSupplier;
import org.eclipse.chemclipse.processing.supplier.IProcessSupplier;
import org.eclipse.chemclipse.processing.supplier.IProcessTypeSupplier;
import org.eclipse.chemclipse.processing.supplier.ProcessExecutionContext;
import org.eclipse.chemclipse.vsd.identifier.unknown.core.UnknownIdentifier;
import org.eclipse.chemclipse.vsd.identifier.unknown.settings.UnknownTargetSettings;
import org.eclipse.chemclipse.vsd.model.core.ISpectrumVSD;
import org.eclipse.chemclipse.vsd.model.core.Ordinate;
import org.eclipse.chemclipse.vsd.model.supplier.ISpectrumProcessSupplier;
import org.osgi.service.component.annotations.Component;

@Component(service = {IProcessTypeSupplier.class})
public class UnknownProcessTypeSupplier implements IProcessTypeSupplier {

	private static final String ID = "org.eclipse.chemclipse.vsd.identifier.unknown";
	private static final String NAME = UnknownIdentifier.IDENTIFIER;
	private static final String DESCRIPTION = "Marks the peaks of a spectrum as unknown and names them by their wavenumber.";

	@Override
	public String getCategory() {

		return ICategories.PEAK_IDENTIFIER;
	}

	@Override
	public Collection<IProcessSupplier<?>> getProcessorSuppliers() {

		return List.of(new ProcessSupplier(this));
	}

	private static final class ProcessSupplier extends AbstractProcessSupplier<UnknownTargetSettings> implements ISpectrumProcessSupplier<UnknownTargetSettings> {

		public ProcessSupplier(IProcessTypeSupplier parent) {

			super(ID, NAME, DESCRIPTION, UnknownTargetSettings.class, parent, DataCategory.VSD);
		}

		@Override
		public boolean isValidFor(ISpectrumVSD spectrum, Ordinate ordinate) {

			return spectrum != null && !spectrum.getPeaks().isEmpty();
		}

		@Override
		public ISpectrumVSD apply(ISpectrumVSD spectrum, UnknownTargetSettings processSettings, ProcessExecutionContext context) throws InterruptedException {

			UnknownTargetSettings settings = processSettings != null ? processSettings : new UnknownTargetSettings();
			int marked = UnknownIdentifier.identify(spectrum.getPeaks(), settings);
			context.addInfoMessage(getName(), marked + " peaks have been marked as unknown.");

			return spectrum;
		}
	}
}
