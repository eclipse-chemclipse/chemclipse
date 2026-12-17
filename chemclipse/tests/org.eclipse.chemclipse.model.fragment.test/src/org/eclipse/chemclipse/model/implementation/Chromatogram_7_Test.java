/*******************************************************************************
 * Copyright (c) 2020, 2026 Lablicate GmbH.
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
package org.eclipse.chemclipse.model.implementation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class Chromatogram_7_Test {

	private Chromatogram chromatogram = new Chromatogram();

	@Test
	public void test1() {

		assertNotNull(chromatogram.getBaselineModel());
	}

	@Test
	public void test2() {

		assertEquals("Default", chromatogram.getActiveBaseline());
	}

	@Test
	public void test3() {

		assertTrue(chromatogram.getBaselineIds().isEmpty());
	}

	@Test
	public void test4() {

		chromatogram.getBaselineModel();
		assertTrue(chromatogram.getBaselineIds().contains("Default"));
	}

	@Test
	public void test5() {

		chromatogram.setActiveBaseline(null);
		assertEquals("Default", chromatogram.getActiveBaseline());
	}

	@Test
	public void test6() {

		chromatogram.setActiveBaseline("");
		assertEquals("Default", chromatogram.getActiveBaseline());
	}

	@Test
	public void test7() {

		chromatogram.removeBaseline("");
		assertEquals("Default", chromatogram.getActiveBaseline());
	}

	@Test
	public void test8() {

		chromatogram.removeBaseline(null);
		assertEquals("Default", chromatogram.getActiveBaseline());
	}
}
