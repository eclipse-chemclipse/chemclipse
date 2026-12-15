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
package org.eclipse.chemclipse.vsd.identifier.unknown.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.eclipse.chemclipse.model.identifier.IIdentificationTarget;
import org.eclipse.chemclipse.vsd.identifier.unknown.settings.UnknownTargetSettings;
import org.eclipse.chemclipse.vsd.model.core.InfraredSpectrumPeak;
import org.eclipse.chemclipse.vsd.model.implementation.SignalInfrared;
import org.eclipse.chemclipse.vsd.model.implementation.SignalRaman;
import org.junit.jupiter.api.Test;

public class UnknownIdentifier_1_Test {

	@Test
	public void testDefaultSettings() {

		InfraredSpectrumPeak peak = createPeak(1716.0d);
		assertEquals(1, UnknownIdentifier.identify(List.of(peak), new UnknownTargetSettings()));
		IIdentificationTarget target = getTarget(peak);
		assertEquals("1716", target.getLibraryInformation().getName());
		assertEquals(UnknownIdentifier.IDENTIFIER, target.getIdentifier());
		assertEquals(80.0f, target.getComparisonResult().getMatchFactor());
	}

	@Test
	public void testNoPeaks() {

		assertEquals(0, UnknownIdentifier.identify(List.of(), new UnknownTargetSettings()));
	}

	@Test
	public void testSeveralPeaks() {

		InfraredSpectrumPeak peak1 = createPeak(1050.0d);
		InfraredSpectrumPeak peak2 = new InfraredSpectrumPeak(new SignalRaman(2920.0d, 1.0d));
		assertEquals(2, UnknownIdentifier.identify(List.of(peak1, peak2), new UnknownTargetSettings()));
		assertEquals("1050", getTarget(peak1).getLibraryInformation().getName());
		assertEquals("2920", getTarget(peak2).getLibraryInformation().getName());
	}

	@Test
	public void testWavenumberIsRounded() {

		InfraredSpectrumPeak peak = createPeak(1715.6d);
		UnknownIdentifier.identify(List.of(peak), new UnknownTargetSettings());
		assertEquals("1716", getTarget(peak).getLibraryInformation().getName());
	}

	@Test
	public void testMatchQuality() {

		UnknownTargetSettings settings = new UnknownTargetSettings();
		settings.setMatchQuality(50.0f);

		InfraredSpectrumPeak peak = createPeak(1716.0d);
		UnknownIdentifier.identify(List.of(peak), settings);
		assertEquals(50.0f, getTarget(peak).getComparisonResult().getMatchFactor());
	}

	@Test
	public void testLimitMatchFactor() {

		UnknownTargetSettings settings = new UnknownTargetSettings();
		settings.setLimitMatchFactor(80.0f);

		InfraredSpectrumPeak identified = createPeak(1716.0d);
		identified.getTargets().add(IIdentificationTarget.createDefaultTarget("Carbonyl", "", "Test", 90.0f));
		InfraredSpectrumPeak uncertain = createPeak(1050.0d);
		uncertain.getTargets().add(IIdentificationTarget.createDefaultTarget("Ether", "", "Test", 70.0f));

		assertEquals(1, UnknownIdentifier.identify(List.of(identified, uncertain), settings));
		assertEquals(1, identified.getTargets().size());
		assertEquals("Carbonyl", getTarget(identified).getLibraryInformation().getName());
		assertEquals(2, uncertain.getTargets().size());
		assertTrue(uncertain.getTargets().stream().anyMatch(target -> "1050".equals(target.getLibraryInformation().getName())));
	}

	@Test
	public void testRepeatedIdentification() {

		InfraredSpectrumPeak peak = createPeak(1716.0d);
		UnknownIdentifier.identify(List.of(peak), new UnknownTargetSettings());
		UnknownIdentifier.identify(List.of(peak), new UnknownTargetSettings());
		assertEquals(1, peak.getTargets().size());
	}

	private static InfraredSpectrumPeak createPeak(double wavenumber) {

		return new InfraredSpectrumPeak(new SignalInfrared(wavenumber, 0.5d));
	}

	private static IIdentificationTarget getTarget(InfraredSpectrumPeak peak) {

		assertEquals(1, peak.getTargets().size());
		return peak.getTargets().iterator().next();
	}
}
