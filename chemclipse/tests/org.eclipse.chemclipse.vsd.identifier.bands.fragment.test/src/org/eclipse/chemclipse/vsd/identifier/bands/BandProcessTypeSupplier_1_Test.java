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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.eclipse.chemclipse.model.targets.TargetSupport;
import org.eclipse.chemclipse.processing.DataCategory;
import org.eclipse.chemclipse.processing.core.DefaultProcessingResult;
import org.eclipse.chemclipse.processing.core.ICategories;
import org.eclipse.chemclipse.processing.supplier.IProcessSupplier;
import org.eclipse.chemclipse.processing.supplier.ProcessExecutionContext;
import org.eclipse.chemclipse.vsd.identifier.bands.settings.BandIdentifierSettings;
import org.eclipse.chemclipse.vsd.model.core.ISpectrumVSD;
import org.eclipse.chemclipse.vsd.model.core.InfraredSpectrumPeak;
import org.eclipse.chemclipse.vsd.model.core.Ordinate;
import org.eclipse.chemclipse.vsd.model.implementation.SignalInfrared;
import org.eclipse.chemclipse.vsd.model.implementation.SpectrumVSD;
import org.eclipse.chemclipse.vsd.model.supplier.ISpectrumProcessSupplier;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.Test;

public class BandProcessTypeSupplier_1_Test {

	/*
	 * A table for the tests, which doesn't depend on the default bands.
	 */
	private static final String BANDS = "1700 | 1750 | C=O stretch; 2900 | 2950 | C-H stretch";

	@Test
	public void testSupplier() {

		BandProcessTypeSupplier processTypeSupplier = new BandProcessTypeSupplier();
		assertEquals(ICategories.PEAK_IDENTIFIER, processTypeSupplier.getCategory());
		assertEquals(1, processTypeSupplier.getProcessorSuppliers().size());

		ISpectrumProcessSupplier<BandIdentifierSettings> supplier = getSupplier();
		assertEquals("org.eclipse.chemclipse.vsd.identifier.bands", supplier.getId());
		assertEquals("Band Identifier", supplier.getName());
		assertEquals(ICategories.PEAK_IDENTIFIER, supplier.getCategory());
		assertEquals(BandIdentifierSettings.class, supplier.getSettingsClass());
		assertTrue(supplier.getSupportedDataTypes().contains(DataCategory.VSD));
	}

	@Test
	public void testValid() {

		ISpectrumProcessSupplier<BandIdentifierSettings> supplier = getSupplier();
		assertTrue(supplier.isValidFor(createSpectrum(), Ordinate.TRANSMITTANCE));
		assertTrue(supplier.isValidFor(createSpectrum(), Ordinate.ABSORBANCE));
		assertTrue(supplier.isValidFor(createSpectrum(), Ordinate.SCATTERING));
	}

	@Test
	public void testNotValidWithoutPeaks() {

		ISpectrumProcessSupplier<BandIdentifierSettings> supplier = getSupplier();
		assertFalse(supplier.isValidFor(null, Ordinate.TRANSMITTANCE));
		assertFalse(supplier.isValidFor(new SpectrumVSD(), Ordinate.TRANSMITTANCE));
	}

	@Test
	public void testApply() throws InterruptedException {

		BandIdentifierSettings settings = new BandIdentifierSettings();
		settings.setBands(BANDS);

		ISpectrumVSD spectrum = createSpectrum();
		DefaultProcessingResult<Object> processingResult = new DefaultProcessingResult<>();
		ISpectrumVSD result = getSupplier().apply(spectrum, settings, new ProcessExecutionContext(new NullProgressMonitor(), processingResult, null));
		assertSame(spectrum, result);
		assertEquals(List.of("C=O stretch", "", "C-H stretch"), getLabels(spectrum));
		assertFalse(processingResult.hasErrorMessages());
	}

	/*
	 * The default bands are used if no settings are given.
	 */
	@Test
	public void testApplyWithoutSettings() throws InterruptedException {

		ISpectrumVSD spectrumDefault = createSpectrum();
		getSupplier().apply(spectrumDefault, new BandIdentifierSettings(), new ProcessExecutionContext(new NullProgressMonitor(), new DefaultProcessingResult<>(), null));

		ISpectrumVSD spectrum = createSpectrum();
		DefaultProcessingResult<Object> processingResult = new DefaultProcessingResult<>();
		getSupplier().apply(spectrum, null, new ProcessExecutionContext(new NullProgressMonitor(), processingResult, null));
		assertEquals(getLabels(spectrumDefault), getLabels(spectrum));
		assertFalse(processingResult.hasErrorMessages());
	}

	@Test
	public void testApplyEmptyTable() throws InterruptedException {

		BandIdentifierSettings settings = new BandIdentifierSettings();
		settings.setBands("");

		ISpectrumVSD spectrum = createSpectrum();
		getSupplier().apply(spectrum, settings, new ProcessExecutionContext(new NullProgressMonitor(), new DefaultProcessingResult<>(), null));
		assertEquals(List.of("", "", ""), getLabels(spectrum));
	}

	@Test
	public void testApplyUserTable() throws InterruptedException {

		BandIdentifierSettings settings = new BandIdentifierSettings();
		settings.setBands("1900 | 2100 | Marker; 1700 | 1720 | Ketone");

		ISpectrumVSD spectrum = createSpectrum();
		getSupplier().apply(spectrum, settings, new ProcessExecutionContext(new NullProgressMonitor(), new DefaultProcessingResult<>(), null));
		assertEquals(List.of("Ketone", "Marker", ""), getLabels(spectrum));
	}

	@SuppressWarnings("unchecked")
	private static ISpectrumProcessSupplier<BandIdentifierSettings> getSupplier() {

		IProcessSupplier<?> processSupplier = new BandProcessTypeSupplier().getProcessorSuppliers().iterator().next();
		return (ISpectrumProcessSupplier<BandIdentifierSettings>)processSupplier;
	}

	/*
	 * A peak in the first band of the table, a peak outside of the bands and a peak in the second band.
	 */
	private static ISpectrumVSD createSpectrum() {

		ISpectrumVSD spectrum = new SpectrumVSD();
		spectrum.getPeaks().add(new InfraredSpectrumPeak(new SignalInfrared(1716.0d, 0.8d)));
		spectrum.getPeaks().add(new InfraredSpectrumPeak(new SignalInfrared(2000.0d, 0.2d)));
		spectrum.getPeaks().add(new InfraredSpectrumPeak(new SignalInfrared(2920.0d, 0.5d)));
		return spectrum;
	}

	/*
	 * The labels as they are shown in the chart.
	 */
	private static List<String> getLabels(ISpectrumVSD spectrum) {

		return spectrum.getPeaks().stream().map(TargetSupport::getBestTargetLibraryField).toList();
	}
}
