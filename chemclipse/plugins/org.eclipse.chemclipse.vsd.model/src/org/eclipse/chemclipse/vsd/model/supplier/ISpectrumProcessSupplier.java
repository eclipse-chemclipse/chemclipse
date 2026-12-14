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
package org.eclipse.chemclipse.vsd.model.supplier;

import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.chemclipse.processing.supplier.IProcessExecutionConsumer;
import org.eclipse.chemclipse.processing.supplier.IProcessSupplier;
import org.eclipse.chemclipse.processing.supplier.IProcessorPreferences;
import org.eclipse.chemclipse.processing.supplier.ProcessExecutionContext;
import org.eclipse.chemclipse.vsd.model.core.ISpectrumVSD;
import org.eclipse.chemclipse.vsd.model.core.Ordinate;

/**
 * A processor that works on a standalone vibrational spectrum.
 */
public interface ISpectrumProcessSupplier<SettingType> extends IProcessSupplier<SettingType> {

	/**
	 * Returns true if this processor is meaningful for the spectrum when it is looked at in the given ordinate.
	 * A search for minima for example applies to transmittance, but not to absorbance.
	 */
	boolean isValidFor(ISpectrumVSD spectrum, Ordinate ordinate);

	/**
	 * Apply this processor to the given {@link ISpectrumVSD}
	 *
	 * @param spectrum
	 *            the {@link ISpectrumVSD} to process
	 * @param processSettings
	 *            settings to use
	 * @return the processed {@link ISpectrumVSD}
	 */
	ISpectrumVSD apply(ISpectrumVSD spectrum, SettingType processSettings, ProcessExecutionContext context) throws InterruptedException;

	static IProcessExecutionConsumer<ISpectrumVSD> createConsumer(ISpectrumVSD spectrum) {

		if(spectrum == null) {
			return null;
		}

		return new IProcessExecutionConsumer<>() {

			AtomicReference<ISpectrumVSD> result = new AtomicReference<>(spectrum);

			@Override
			public <X> void execute(IProcessorPreferences<X> preferences, ProcessExecutionContext context) throws Exception {

				IProcessSupplier<X> supplier = preferences.getSupplier();
				if(supplier instanceof ISpectrumProcessSupplier<X> spectrumProcessSupplier) {
					result.set(spectrumProcessSupplier.apply(getResult(), preferences.getSettings(), context));
				}
			}

			@Override
			public <X> boolean canExecute(IProcessorPreferences<X> preferences) {

				IProcessSupplier<X> supplier = preferences.getSupplier();
				return (supplier instanceof ISpectrumProcessSupplier<?>);
			}

			@Override
			public ISpectrumVSD getResult() {

				return result.get();
			}

			@Override
			public IProcessExecutionConsumer<ISpectrumVSD> withResult(Object initialResult) {

				if(initialResult instanceof ISpectrumVSD spectrumVSD) {
					return ISpectrumProcessSupplier.createConsumer(spectrumVSD);
				}
				return null;
			}
		};
	}
}
