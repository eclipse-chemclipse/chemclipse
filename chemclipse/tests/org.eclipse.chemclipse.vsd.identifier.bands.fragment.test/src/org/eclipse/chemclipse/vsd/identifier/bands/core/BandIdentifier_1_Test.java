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
package org.eclipse.chemclipse.vsd.identifier.bands.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.eclipse.chemclipse.model.identifier.IComparisonResult;
import org.eclipse.chemclipse.model.identifier.IIdentificationTarget;
import org.eclipse.chemclipse.model.targets.TargetSupport;
import org.eclipse.chemclipse.vsd.identifier.bands.model.Band;
import org.eclipse.chemclipse.vsd.model.core.InfraredSpectrumPeak;
import org.eclipse.chemclipse.vsd.model.implementation.SignalInfrared;
import org.eclipse.chemclipse.vsd.model.implementation.SignalRaman;
import org.junit.jupiter.api.Test;

public class BandIdentifier_1_Test {

	private static final Band CARBONYL = new Band(1670.0d, 1780.0d, "C=O stretch");
	private static final Band ALKANE = new Band(2850.0d, 3000.0d, "C-H stretch");
	private static final Band HYDROXY = new Band(3200.0d, 3550.0d, "O-H stretch");
	private static final Band AMINE = new Band(3300.0d, 3500.0d, "N-H stretch");

	@Test
	public void testInsideRange() {

		InfraredSpectrumPeak peak = createPeak(1716.0d);
		assertEquals(1, BandIdentifier.identify(List.of(peak), List.of(CARBONYL, ALKANE)));
		assertEquals(Set.of("C=O stretch"), getNames(peak));

		IIdentificationTarget target = peak.getTargets().iterator().next();
		assertEquals(BandIdentifier.IDENTIFIER, target.getIdentifier());
		assertEquals(IComparisonResult.FACTOR_BEST_MATCH, target.getComparisonResult().getMatchFactor());
	}

	@Test
	public void testOutsideRange() {

		InfraredSpectrumPeak peak = createPeak(2100.0d);
		assertEquals(0, BandIdentifier.identify(List.of(peak), List.of(CARBONYL, ALKANE)));
		assertTrue(peak.getTargets().isEmpty());
	}

	@Test
	public void testBorders() {

		InfraredSpectrumPeak start = createPeak(1670.0d);
		InfraredSpectrumPeak stop = createPeak(1780.0d);
		assertEquals(2, BandIdentifier.identify(List.of(start, stop), List.of(CARBONYL)));
	}

	@Test
	public void testSeveralPeaks() {

		InfraredSpectrumPeak peak1 = createPeak(1716.0d);
		InfraredSpectrumPeak peak2 = createPeak(2100.0d);
		InfraredSpectrumPeak peak3 = new InfraredSpectrumPeak(new SignalRaman(2920.0d, 1.0d));
		assertEquals(2, BandIdentifier.identify(List.of(peak1, peak2, peak3), List.of(CARBONYL, ALKANE)));
		assertEquals(Set.of("C=O stretch"), getNames(peak1));
		assertEquals(Set.of(), getNames(peak2));
		assertEquals(Set.of("C-H stretch"), getNames(peak3));
	}

	@Test
	public void testOverlappingBands() {

		InfraredSpectrumPeak peak = createPeak(3400.0d);
		assertEquals(1, BandIdentifier.identify(List.of(peak), List.of(HYDROXY, AMINE)));
		assertEquals(Set.of("O-H stretch", "N-H stretch"), getNames(peak));
	}

	@Test
	public void testNoBands() {

		InfraredSpectrumPeak peak = createPeak(1716.0d);
		assertEquals(0, BandIdentifier.identify(List.of(peak), List.of()));
		assertEquals(0, BandIdentifier.identify(List.of(), List.of(CARBONYL)));
		assertTrue(peak.getTargets().isEmpty());
	}

	@Test
	public void testBandWithoutLabel() {

		InfraredSpectrumPeak peak = createPeak(1716.0d);
		assertEquals(0, BandIdentifier.identify(List.of(peak), List.of(new Band(1670.0d, 1780.0d, ""))));
		assertTrue(peak.getTargets().isEmpty());
	}

	@Test
	public void testRepeatedIdentification() {

		InfraredSpectrumPeak peak = createPeak(1716.0d);
		BandIdentifier.identify(List.of(peak), List.of(CARBONYL));
		BandIdentifier.identify(List.of(peak), List.of(CARBONYL));
		assertEquals(1, peak.getTargets().size());
	}

	/*
	 * The band is shown in the spectrum instead of the wavenumber of an unknown target.
	 */
	@Test
	public void testPreferredToUnknownTarget() {

		InfraredSpectrumPeak peak = createPeak(1716.0d);
		peak.getTargets().add(IIdentificationTarget.createDefaultTarget("1716", "", "Unknown Target", 80.0f));
		BandIdentifier.identify(List.of(peak), List.of(CARBONYL));
		assertEquals(2, peak.getTargets().size());
		assertEquals("C=O stretch", TargetSupport.getBestTargetLibraryField(peak));
	}

	private static InfraredSpectrumPeak createPeak(double wavenumber) {

		return new InfraredSpectrumPeak(new SignalInfrared(wavenumber, 0.5d));
	}

	private static Set<String> getNames(InfraredSpectrumPeak peak) {

		return peak.getTargets().stream().map(target -> target.getLibraryInformation().getName()).collect(Collectors.toSet());
	}
}
