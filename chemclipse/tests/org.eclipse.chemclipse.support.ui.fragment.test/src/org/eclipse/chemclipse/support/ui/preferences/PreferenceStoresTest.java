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
 * Aleksandar Kurtakov - initial API and implementation
 *******************************************************************************/
package org.eclipse.chemclipse.support.ui.preferences;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.eclipse.chemclipse.support.preferences.AbstractPreferenceSupplier;
import org.eclipse.chemclipse.support.preferences.IPreferenceSupplier;
import org.eclipse.jface.preference.IPreferenceStore;
import org.junit.jupiter.api.Test;

public class PreferenceStoresTest {

	private static final String NODE = "org.eclipse.chemclipse.support.ui.fragment.test.preferenceStores";
	private static final String P_VALUE = "value";

	public static class TestPreferenceSupplier extends AbstractPreferenceSupplier {

		@Override
		public String getPreferenceNode() {

			return NODE;
		}

		@Override
		public void initializeDefaults() {

			putDefault(P_VALUE, 1);
		}
	}

	@Test
	public void testStoresShareValues() {

		IPreferenceSupplier preferenceSupplier = AbstractPreferenceSupplier.INSTANCE(TestPreferenceSupplier.class);
		IPreferenceStore preferenceStore = PreferenceStores.create(preferenceSupplier);
		IPreferenceStore otherPreferenceStore = PreferenceStores.create(preferenceSupplier);
		preferenceStore.setValue(P_VALUE, 2);
		assertEquals(2, otherPreferenceStore.getInt(P_VALUE));
	}

	@Test
	public void testDefaults() {

		IPreferenceStore preferenceStore = PreferenceStores.create(AbstractPreferenceSupplier.INSTANCE(TestPreferenceSupplier.class));
		assertEquals(1, preferenceStore.getDefaultInt(P_VALUE));
	}

	@Test
	public void testValueInNodeOfSupplier() {

		IPreferenceSupplier preferenceSupplier = AbstractPreferenceSupplier.INSTANCE(TestPreferenceSupplier.class);
		PreferenceStores.create(preferenceSupplier).setValue(P_VALUE, 3);
		assertEquals(3, preferenceSupplier.getInteger(P_VALUE));
	}
}
