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
import org.eclipse.chemclipse.vsd.identifier.unknown.settings.UnknownTargetSettings;
import org.eclipse.chemclipse.vsd.model.core.ISpectrumVSD;
import org.eclipse.chemclipse.vsd.model.core.InfraredSpectrumPeak;
import org.eclipse.chemclipse.vsd.model.core.Ordinate;
import org.eclipse.chemclipse.vsd.model.implementation.SignalInfrared;
import org.eclipse.chemclipse.vsd.model.implementation.SpectrumVSD;
import org.eclipse.chemclipse.vsd.model.supplier.ISpectrumProcessSupplier;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.junit.jupiter.api.Test;

public class UnknownProcessTypeSupplier_1_Test {

	@Test
	public void testSupplier() {

		UnknownProcessTypeSupplier processTypeSupplier = new UnknownProcessTypeSupplier();
		assertEquals(ICategories.PEAK_IDENTIFIER, processTypeSupplier.getCategory());
		assertEquals(1, processTypeSupplier.getProcessorSuppliers().size());

		ISpectrumProcessSupplier<UnknownTargetSettings> supplier = getSupplier();
		assertEquals("org.eclipse.chemclipse.vsd.identifier.unknown", supplier.getId());
		assertEquals("Unknown Target", supplier.getName());
		assertEquals(ICategories.PEAK_IDENTIFIER, supplier.getCategory());
		assertEquals(UnknownTargetSettings.class, supplier.getSettingsClass());
		assertTrue(supplier.getSupportedDataTypes().contains(DataCategory.VSD));
	}

	@Test
	public void testValid() {

		ISpectrumProcessSupplier<UnknownTargetSettings> supplier = getSupplier();
		assertTrue(supplier.isValidFor(createSpectrum(), Ordinate.TRANSMITTANCE));
		assertTrue(supplier.isValidFor(createSpectrum(), Ordinate.ABSORBANCE));
		assertTrue(supplier.isValidFor(createSpectrum(), Ordinate.SCATTERING));
	}

	@Test
	public void testNotValidWithoutPeaks() {

		ISpectrumProcessSupplier<UnknownTargetSettings> supplier = getSupplier();
		assertFalse(supplier.isValidFor(null, Ordinate.TRANSMITTANCE));
		assertFalse(supplier.isValidFor(new SpectrumVSD(), Ordinate.TRANSMITTANCE));
	}

	@Test
	public void testApply() throws InterruptedException {

		ISpectrumVSD spectrum = createSpectrum();
		DefaultProcessingResult<Object> processingResult = new DefaultProcessingResult<>();
		ISpectrumVSD result = getSupplier().apply(spectrum, new UnknownTargetSettings(), new ProcessExecutionContext(new NullProgressMonitor(), processingResult, null));
		assertSame(spectrum, result);
		assertEquals(List.of("1050", "1716"), getLabels(spectrum));
		assertFalse(processingResult.hasErrorMessages());
	}

	@Test
	public void testApplyWithoutSettings() throws InterruptedException {

		ISpectrumVSD spectrum = createSpectrum();
		getSupplier().apply(spectrum, null, new ProcessExecutionContext(new NullProgressMonitor(), new DefaultProcessingResult<>(), null));
		assertEquals(List.of("1050", "1716"), getLabels(spectrum));
	}

	@SuppressWarnings("unchecked")
	private static ISpectrumProcessSupplier<UnknownTargetSettings> getSupplier() {

		IProcessSupplier<?> processSupplier = new UnknownProcessTypeSupplier().getProcessorSuppliers().iterator().next();
		return (ISpectrumProcessSupplier<UnknownTargetSettings>)processSupplier;
	}

	private static ISpectrumVSD createSpectrum() {

		ISpectrumVSD spectrum = new SpectrumVSD();
		spectrum.getPeaks().add(new InfraredSpectrumPeak(new SignalInfrared(1050.0d, 0.3d)));
		spectrum.getPeaks().add(new InfraredSpectrumPeak(new SignalInfrared(1716.0d, 0.8d)));
		return spectrum;
	}

	/*
	 * The labels as they are shown in the chart.
	 */
	private static List<String> getLabels(ISpectrumVSD spectrum) {

		return spectrum.getPeaks().stream().map(TargetSupport::getBestTargetLibraryField).toList();
	}
}
