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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;

import org.eclipse.chemclipse.processing.core.DefaultProcessingResult;
import org.eclipse.chemclipse.processing.core.ICategories;
import org.eclipse.chemclipse.processing.supplier.IProcessSupplier;
import org.eclipse.chemclipse.processing.supplier.ProcessExecutionContext;
import org.eclipse.chemclipse.vsd.model.core.ISpectrumVSD;
import org.eclipse.chemclipse.vsd.model.core.InfraredSpectrumPeak;
import org.eclipse.chemclipse.vsd.model.core.Ordinate;
import org.eclipse.chemclipse.vsd.model.implementation.SignalInfrared;
import org.eclipse.chemclipse.vsd.model.implementation.SignalRaman;
import org.eclipse.chemclipse.vsd.model.implementation.SpectrumVSD;
import org.eclipse.chemclipse.vsd.model.supplier.ISpectrumProcessSupplier;
import org.eclipse.chemclipse.vsd.peakpicker.extrema.settings.ExtremaDetectorSettings;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.Test;

public class ExtremaProcessTypeSupplier_1_Test {

	private static final String ID_MAXIMA = "org.eclipse.chemclipse.vsd.peakpicker.extrema.maxima";
	private static final String ID_MINIMA = "org.eclipse.chemclipse.vsd.peakpicker.extrema.minima";

	@Test
	public void testSuppliers() {

		ExtremaProcessTypeSupplier processTypeSupplier = new ExtremaProcessTypeSupplier();
		assertEquals(ICategories.PEAK_PICKER, processTypeSupplier.getCategory());
		assertEquals(2, processTypeSupplier.getProcessorSuppliers().size());
		assertEquals(ICategories.PEAK_PICKER, getSupplier(ID_MAXIMA).getCategory());
		assertEquals(ExtremaDetectorSettings.class, getSupplier(ID_MINIMA).getSettingsClass());
	}

	@Test
	public void testValidMaxima() {

		ISpectrumProcessSupplier<ExtremaDetectorSettings> supplier = getSupplier(ID_MAXIMA);
		assertTrue(supplier.isValidFor(createInfraredSpectrum(), Ordinate.ABSORBANCE));
		assertTrue(supplier.isValidFor(createRamanSpectrum(), Ordinate.SCATTERING));
		assertFalse(supplier.isValidFor(createInfraredSpectrum(), Ordinate.TRANSMITTANCE));
	}

	@Test
	public void testValidMinima() {

		ISpectrumProcessSupplier<ExtremaDetectorSettings> supplier = getSupplier(ID_MINIMA);
		assertTrue(supplier.isValidFor(createInfraredSpectrum(), Ordinate.TRANSMITTANCE));
		assertFalse(supplier.isValidFor(createInfraredSpectrum(), Ordinate.ABSORBANCE));
		assertFalse(supplier.isValidFor(createRamanSpectrum(), Ordinate.SCATTERING));
	}

	@Test
	public void testNotValidWithoutSignals() {

		assertFalse(getSupplier(ID_MAXIMA).isValidFor(null, Ordinate.ABSORBANCE));
		assertFalse(getSupplier(ID_MAXIMA).isValidFor(new SpectrumVSD(), Ordinate.ABSORBANCE));
		assertFalse(getSupplier(ID_MINIMA).isValidFor(new SpectrumVSD(), Ordinate.TRANSMITTANCE));
	}

	@Test
	public void testApplyMaxima() throws InterruptedException {

		ISpectrumVSD spectrum = createInfraredSpectrum();
		assertTrue(spectrum.getPeaks().isEmpty());
		DefaultProcessingResult<Object> processingResult = new DefaultProcessingResult<>();
		getSupplier(ID_MAXIMA).apply(spectrum, new ExtremaDetectorSettings(), new ProcessExecutionContext(new NullProgressMonitor(), processingResult, null));
		assertEquals(List.of(1000.0d), getWavenumbers(spectrum));
		assertFalse(processingResult.hasErrorMessages());
	}

	@Test
	public void testApplyMinimaReplaces() throws InterruptedException {

		ISpectrumVSD spectrum = createInfraredSpectrum();
		spectrum.getPeaks().add(new InfraredSpectrumPeak(new SignalInfrared(500.0d, 0.0d)));
		getSupplier(ID_MINIMA).apply(spectrum, null, new ProcessExecutionContext(new NullProgressMonitor(), new DefaultProcessingResult<>(), null));
		assertEquals(List.of(1000.0d), getWavenumbers(spectrum));
	}

	@Test
	public void testApplyRaman() throws InterruptedException {

		ISpectrumVSD spectrum = createRamanSpectrum();
		getSupplier(ID_MAXIMA).apply(spectrum, new ExtremaDetectorSettings(), new ProcessExecutionContext(new NullProgressMonitor(), new DefaultProcessingResult<>(), null));
		assertEquals(List.of(1000.0d), getWavenumbers(spectrum));
	}

	@SuppressWarnings("unchecked")
	private static ISpectrumProcessSupplier<ExtremaDetectorSettings> getSupplier(String id) {

		for(IProcessSupplier<?> processSupplier : new ExtremaProcessTypeSupplier().getProcessorSuppliers()) {
			if(processSupplier.getId().equals(id)) {
				return (ISpectrumProcessSupplier<ExtremaDetectorSettings>)processSupplier;
			}
		}
		return fail("The supplier is missing: " + id);
	}

	/*
	 * A single band at 1000 1/cm.
	 */
	private static ISpectrumVSD createInfraredSpectrum() {

		ISpectrumVSD spectrum = new SpectrumVSD();
		for(int wavenumber = 900; wavenumber <= 1100; wavenumber += 2) {
			spectrum.getScanVSD().getProcessedSignals().add(new SignalInfrared(wavenumber, getIntensity(wavenumber)));
		}
		return spectrum;
	}

	private static ISpectrumVSD createRamanSpectrum() {

		ISpectrumVSD spectrum = new SpectrumVSD();
		for(int wavenumber = 900; wavenumber <= 1100; wavenumber += 2) {
			spectrum.getScanVSD().getProcessedSignals().add(new SignalRaman(wavenumber, getIntensity(wavenumber)));
		}
		return spectrum;
	}

	private static double getIntensity(double wavenumber) {

		double distance = wavenumber - 1000.0d;
		return 0.05d + Math.exp(-distance * distance / 450.0d);
	}

	private static List<Double> getWavenumbers(ISpectrumVSD spectrum) {

		return spectrum.getPeaks().stream().map(InfraredSpectrumPeak::getWavenumber).toList();
	}
}
