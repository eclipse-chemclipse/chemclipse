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

import java.util.Map;

import org.eclipse.chemclipse.support.preferences.IPreferenceSupplier;
import org.eclipse.jface.preference.IPreferenceStore;
import org.eclipse.jface.preference.ScopedPreferenceStore;

/**
 * Creates the preference store of a preference supplier, e.g. for a preference page, so
 * that no activator is needed to hold it.
 */
public final class PreferenceStores {

	private PreferenceStores() {

	}

	/**
	 * Creates a store for the scope and node of the supplier, with its default values. Stores of
	 * the same node share their values, as they read and write the node directly.
	 */
	public static IPreferenceStore create(IPreferenceSupplier preferenceSupplier) {

		ScopedPreferenceStore preferenceStore = new ScopedPreferenceStore(preferenceSupplier.getScopeContext(), preferenceSupplier.getPreferenceNode());
		for(Map.Entry<String, String> entry : preferenceSupplier.getDefaultValues().entrySet()) {
			preferenceStore.setDefault(entry.getKey(), entry.getValue());
		}
		return preferenceStore;
	}
}
