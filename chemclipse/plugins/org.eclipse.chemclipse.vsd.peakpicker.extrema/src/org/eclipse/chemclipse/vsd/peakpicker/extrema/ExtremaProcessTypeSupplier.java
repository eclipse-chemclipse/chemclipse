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
package org.eclipse.chemclipse.vsd.peakpicker.extrema;

import java.util.Collection;
import java.util.List;

import org.eclipse.chemclipse.processing.DataCategory;
import org.eclipse.chemclipse.processing.core.ICategories;
import org.eclipse.chemclipse.processing.supplier.AbstractProcessSupplier;
import org.eclipse.chemclipse.processing.supplier.IProcessSupplier;
import org.eclipse.chemclipse.processing.supplier.IProcessTypeSupplier;
import org.eclipse.chemclipse.processing.supplier.ProcessExecutionContext;
import org.eclipse.chemclipse.vsd.model.core.ISignalVSD;
import org.eclipse.chemclipse.vsd.model.core.ISpectrumVSD;
import org.eclipse.chemclipse.vsd.model.core.InfraredSpectrumPeak;
import org.eclipse.chemclipse.vsd.model.core.Ordinate;
import org.eclipse.chemclipse.vsd.model.supplier.ISpectrumProcessSupplier;
import org.eclipse.chemclipse.vsd.peakpicker.extrema.core.ExtremaDetector;
import org.eclipse.chemclipse.vsd.peakpicker.extrema.core.ExtremumType;
import org.eclipse.chemclipse.vsd.peakpicker.extrema.settings.ExtremaDetectorSettings;
import org.osgi.service.component.annotations.Component;

@Component(service = {IProcessTypeSupplier.class})
public class ExtremaProcessTypeSupplier implements IProcessTypeSupplier {

	private static final String ID_MAXIMA = "org.eclipse.chemclipse.vsd.peakpicker.extrema.maxima";
	private static final String NAME_MAXIMA = "Local Maxima";
	private static final String DESCRIPTION_MAXIMA = "Searches the bands of a spectrum as maxima of the absorbance or scattering.";

	private static final String ID_MINIMA = "org.eclipse.chemclipse.vsd.peakpicker.extrema.minima";
	private static final String NAME_MINIMA = "Local Minima";
	private static final String DESCRIPTION_MINIMA = "Searches the bands of a spectrum as minima of the transmittance.";

	@Override
	public String getCategory() {

		return ICategories.PEAK_PICKER;
	}

	@Override
	public Collection<IProcessSupplier<?>> getProcessorSuppliers() {

		return List.of( //
				new ProcessSupplier(ID_MAXIMA, NAME_MAXIMA, DESCRIPTION_MAXIMA, ExtremumType.MAXIMA, this), //
				new ProcessSupplier(ID_MINIMA, NAME_MINIMA, DESCRIPTION_MINIMA, ExtremumType.MINIMA, this) //
		);
	}

	private static final class ProcessSupplier extends AbstractProcessSupplier<ExtremaDetectorSettings> implements ISpectrumProcessSupplier<ExtremaDetectorSettings> {

		private final ExtremumType extremumType;

		public ProcessSupplier(String id, String name, String description, ExtremumType extremumType, IProcessTypeSupplier parent) {

			super(id, name, description, ExtremaDetectorSettings.class, parent, DataCategory.VSD);
			this.extremumType = extremumType;
		}

		@Override
		public boolean isValidFor(ISpectrumVSD spectrum, Ordinate ordinate) {

			if(spectrum == null || spectrum.getScanVSD().getProcessedSignals().isEmpty()) {
				return false;
			}

			if(extremumType == ExtremumType.MINIMA) {
				return ordinate == Ordinate.TRANSMITTANCE;
			} else {
				return ordinate != Ordinate.TRANSMITTANCE;
			}
		}

		@Override
		public ISpectrumVSD apply(ISpectrumVSD spectrum, ExtremaDetectorSettings processSettings, ProcessExecutionContext context) throws InterruptedException {

			ExtremaDetectorSettings settings = processSettings != null ? processSettings : new ExtremaDetectorSettings();
			/*
			 * Signals without an absorbance, like Raman, are evaluated by their intensity.
			 */
			Ordinate ordinate = extremumType == ExtremumType.MINIMA ? Ordinate.TRANSMITTANCE : Ordinate.ABSORBANCE;
			List<ISignalVSD> extrema = ExtremaDetector.detect(spectrum.getScanVSD().getProcessedSignals(), ordinate, extremumType, settings);

			List<InfraredSpectrumPeak> peaks = spectrum.getPeaks();
			peaks.clear();
			for(ISignalVSD extremum : extrema) {
				peaks.add(new InfraredSpectrumPeak(extremum));
			}
			context.addInfoMessage(getName(), "The detector has found " + extrema.size() + (extremumType == ExtremumType.MINIMA ? " minima." : " maxima."));

			return spectrum;
		}
	}
}
